const { resolve } = require("node:path");
const { writeFileSync } = require("node:fs");

const loaderPath = resolve(config.basePath, "loader.mjs")

const imports = config.files
    .map((file) => {
        if (typeof file === "object") file = file.pattern;
        return `await import ("${file}");`
    })
    .join("\n");

writeFileSync(loaderPath, `\
const originalKarmaLoader = window.__karma__.loaded
window.__karma__.loaded = () => {}

import Olm from '@matrix-org/olm';
import olmWasm from '@matrix-org/olm/olm.wasm';

await Olm.init({ locateFile: (path, prefix) => olmWasm });

${imports}

originalKarmaLoader.call(window.__karma__)
`)

config.files = [ loaderPath ];
config.preprocessors = { [loaderPath]: ["webpack"] };