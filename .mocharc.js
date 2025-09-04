const path = require("path");

const nodeModules = path.resolve(__dirname, "build", "js", "node_modules");

module.paths.push(nodeModules);

(async () => {
    global.Olm = require("@matrix-org/olm");
    Olm.init();
})();
