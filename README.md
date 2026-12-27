# meta-arches

## Overview

meta-arches is the Yocto layer for Arches on NVIDIA Jetson, holding recipes, image definitions, partition layouts and OTA configuration. It is consumed by a BitBake build.

## How it fits

![How meta-arches fits in](docs/diagrams/system.drawio.svg)

Arches-OS includes this layer. Its recipes build Arches-HAL, Arches-Client and Arches-Instrumentation, and package Arches-Configuration from release tarballs.

## Getting started

See [Getting started](docs/getting-started.md).

More detail: [Overview](docs/overview.md).

## License

Dual licensed: AGPL-3.0-only (see [LICENSE](LICENSE)), or a production license for closed-source products (contact info@soccentric.com). Third-party code keeps its own license.
