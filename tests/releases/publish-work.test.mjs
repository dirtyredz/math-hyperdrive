import assert from "node:assert/strict";
import { existsSync, readFileSync, rmSync, writeFileSync } from "node:fs";
import { join } from "node:path";
import { test } from "node:test";
import { signed } from "../../src/android/releases/contract.mjs";
import {
  withPublishWork,
  checkHistory,
} from "../../src/android/releases/publish-work.mjs";

for (const fail of [false, true]) {
  test("removes publish work after " + (fail ? "failure" : "success"), (t) => {
    let attempt;
    const run = () =>
      withPublishWork((work) => {
        attempt = work;
        t.after(() => rmSync(work, { recursive: true, force: true }));
        writeFileSync(join(work, signed), "new");
        if (fail) throw Error("interrupted");
      });
    if (fail) assert.throws(run, /interrupted/);
    else run();
    assert.ok(attempt);
    assert.equal(existsSync(attempt), false);
  });
}

test("previous releases use one empty slot separate from the new APK", (t) => {
  withPublishWork((work) => {
    t.after(() => rmSync(work, { recursive: true, force: true }));
    const target = join(work, signed);
    writeFileSync(target, "new");
    const slots = new Set();
    const checked = [];
    function release(command, tag, pattern, name, flag, directory) {
      assert.deepEqual(
        [command, pattern, name, flag],
        ["download", "-p", signed, "-D"],
      );
      const file = join(directory, name);
      slots.add(file);
      writeFileSync(file, tag, { flag: "wx" });
    }
    function verified(file) {
      const tag = readFileSync(file, "utf8");
      checked.push(tag);
      return { code: 1, name: tag.slice(1) };
    }
    checkHistory(
      work,
      "v1.0.1\nv1.0.0\nv0.1.0-s1",
      { code: 2 },
      release,
      verified,
    );
    assert.deepEqual(checked, ["v1.0.1", "v1.0.0"]);
    assert.equal(slots.size, 1);
    assert.equal(readFileSync(target, "utf8"), "new");
  });
});
