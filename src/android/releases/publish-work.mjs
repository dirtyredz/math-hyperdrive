import { mkdirSync, mkdtempSync, rmSync } from "node:fs";
import { join } from "node:path";
import { signed } from "./contract.mjs";

export function withPublishWork(publish) {
  mkdirSync(".tmp", { recursive: true });
  const work = mkdtempSync(".tmp/release-");
  try {
    publish(work);
  } finally {
    rmSync(work, { recursive: true, force: true, maxRetries: 3 });
  }
}

export function checkHistory(work, published, expected, release, verified) {
  const directory = join(work, "prior");
  mkdirSync(directory);
  const file = join(directory, signed);
  for (const prior of published ? published.split(/\r?\n/) : []) {
    if (/^v\d+\.\d+\.\d+-s\d+$/.test(prior)) continue;
    if (!/^v\d+\.\d+\.\d+$/.test(prior))
      throw new Error("Unexpected previous release");
    release("download", prior, "-p", signed, "-D", directory);
    const previous = verified(file);
    if (!(previous.code < expected.code && "v" + previous.name === prior))
      throw new Error("Increase versionCode");
    rmSync(file);
  }
}
