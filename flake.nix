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

      perSystem = { pkgs, ... }: {
        devShells.default = pkgs.mkShell {
          JAVA_HOME = "${pkgs.temurin-bin-17}";

          packages =
            with pkgs;
            [
              (sbt.override { jre = temurin-bin-17; }) # CI's default JVM is Temurin 17
              temurin-bin-17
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
      };
    };
}
