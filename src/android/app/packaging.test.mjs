import assert from "node:assert/strict";
import { createHash } from "node:crypto";
import { readFileSync } from "node:fs";
import test from "node:test";
import { repo, signed } from "../releases/contract.mjs";

const app = (name) => readFileSync(new URL(name, import.meta.url));
const gradle = app("build.gradle.kts").toString();

test("release updates advance beyond 0.1.27", () => {
  const version = app("version.properties").toString();
  const code = Number(/^versionCode=(\d+)$/m.exec(version)?.[1]);
  assert.ok(
    Number.isSafeInteger(code) && code > 28,
    "versionCode must exceed 28",
  );
  assert.match(
    gradle,
    /versionCode = appVersion\.getProperty\("versionCode"\)\.toInt\(\)/,
  );
});

test("Locker displays the version from the installed package", () => {
  assert.match(
    gradle,
    /versionName = appVersion\.getProperty\("versionName"\)/,
  );
  const locker = app(
    "src/main/kotlin/com/dirtyredz/astromath/players/Locker.kt",
  ).toString();
  assert.match(
    locker,
    /getPackageInfo\(context\.packageName, 0\)\.versionName/,
  );
  assert.match(locker, /label\("v\$version"/);
});

test("API 28 releases keep the published package and debug installs separately", () => {
  assert.match(gradle, /^\s*minSdk = 28\s*$/m);
  const base = /applicationId = "([^"]+)"/.exec(gradle)[1];
  for (const [variant, expected] of [
    ["release", "com.dirtyredz.astromath.debug"],
    ["debug", "com.dirtyredz.astromath.dev"],
  ]) {
    const block = new RegExp(variant + "\\s*\\{([^}]*)\\}").exec(gradle)[1];
    const suffix = /applicationIdSuffix = "([^"]+)"/.exec(block)[1];
    assert.equal(base + suffix, expected);
  }
});

test("only debug uses the shared validator keystore", () => {
  const debug = /signingConfigs\.getByName\("debug"\)\s*\{[^}]*\}/;
  const config = debug.exec(gradle)?.[0];
  assert.ok(config, "missing shared debug signing config");
  assert.match(config, /storeFile = file\("validator\.keystore"\)/);
  assert.doesNotMatch(gradle.replace(debug, ""), /signingConfig|storeFile/);
  assert.equal(
    createHash("sha256").update(app("validator.keystore")).digest("hex"),
    "ab8f4b75481720b5e174cae7553a8418f7e174a12571a90c3686ae58da3bd096",
  );
});

test("in-app updates match the publisher and share only their cache", () => {
  const updater = app(
    "src/main/kotlin/com/dirtyredz/astromath/settings/ReleaseUpdater.kt",
  ).toString();
  assert.ok(updater.includes(`const val repo = "${repo}"`), "repository");
  assert.ok(updater.includes(`const val apk = "${signed}"`), "asset");
  assert.match(gradle, /file\("releases\/signing-certificate\.json"\)/);
  assert.match(gradle, /"SIGNER_SHA256", "\\"\$signer\\""/);

  const manifest = app("src/main/AndroidManifest.xml").toString();
  assert.deepEqual(
    [...manifest.matchAll(/<uses-permission android:name="([^"]+)"/g)].map(
      ([, name]) => name,
    ),
    [
      "android.permission.INTERNET",
      "android.permission.REQUEST_INSTALL_PACKAGES",
    ],
  );
  const provider = /<provider [^>]*>/.exec(manifest)[0];
  assert.ok(
    provider.includes('android:authorities="${applicationId}.updates"'),
  );
  assert.ok(provider.includes('android:exported="false"'));
  assert.equal(
    app("src/main/res/xml/update_paths.xml").toString().replace(/\s+/g, " "),
    '<paths> <cache-path name="updates" path="updates/" /> </paths> ',
  );
});

test("both launcher entries use the adaptive icon", () => {
  const manifest = app("src/main/AndroidManifest.xml").toString();
  assert.ok(
    manifest.includes('android:icon="@mipmap/ic_launcher"'),
    "missing icon",
  );
  assert.ok(
    manifest.includes('android:roundIcon="@mipmap/ic_launcher"'),
    "missing round icon",
  );
  const icon = app("src/main/res/mipmap-anydpi/ic_launcher.xml").toString();
  for (const layer of ["background", "foreground", "monochrome"]) {
    assert.ok(
      icon.includes(`<${layer} android:drawable="@drawable/launcher_${layer}"`),
    );
    assert.match(
      app(`src/main/res/drawable/launcher_${layer}.xml`).toString(),
      /<vector /,
    );
  }
});
