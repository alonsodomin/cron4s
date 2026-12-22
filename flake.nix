{
  description = "cron4s development environment";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
    flake-parts.url = "github:hercules-ci/flake-parts";
  };

  outputs =
    inputs@{ flake-parts, ... }:
    flake-parts.lib.mkFlake { inherit inputs; } {
      systems = [
        "x86_64-linux"
        "aarch64-linux"
        "aarch64-darwin"
      ];

      perSystem = { pkgs, ... }:
        let
          mkDevShell = jdk:
            pkgs.mkShell {
              JAVA_HOME = "${jdk}";

              packages =
                with pkgs;
                [
                  (sbt.override { jre = jdk; })
                  jdk
                  metals
                  nodejs # Scala.js NodeJSEnv, npm and Docusaurus site generation
                  yarn # Docusaurus SBT plugin's package manager
                  clang # Scala Native 0.5 linker (needs LLVM/Clang 16+)
                  zlib
                  git # build.sbt runs `git rev-parse HEAD` for JS source maps
                ]
                ++ pkgs.lib.optionals pkgs.stdenv.isLinux [ pkgs.libunwind ];

              shellHook = ''
                export LLVM_BIN="${pkgs.clang}/bin"
              '';
            };

          jdk17 = mkDevShell pkgs.temurin-bin-17;
          jdk21 = mkDevShell pkgs.temurin-bin-21;
          jdk25 = mkDevShell pkgs.temurin-bin-25;
        in
        {
          devShells = {
            inherit jdk17 jdk21 jdk25;
            default = jdk25;
          };
        };
    };
}
