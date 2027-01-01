# meta-arches

Yocto layer for Arches on NVIDIA Jetson Orin.

Arches-OS adds this layer to its build to create flashable Linux images and update packages. The layer holds the image recipes, board changes, system services and update scripts. Most users should build through [Arches-OS](https://github.com/soccentric-arches/Arches-OS) and come here to change what goes into an image.

## Features

- Production, validation and 20 market-specific images
- Feature switches for middleware, cloud, debug, SDK and instrumentation packages
- SWUpdate A/B updates with signed packages and no web server
- Persistent `/pst` partition for Instrumentation, and a `/home` that updates keep
- Build-time checks of the image contents
- WebConfig packaged from release archives in `recipes-core/webconfig/files/`

## Status

Known gaps:

- **Update confirmation is broken.** `swupdate-bootcheck.sh` contains unresolved merge markers and cannot run, so a new slot is not confirmed or rolled back. Do not rely on updates until this is fixed.
- **No results recorded.** No build, boot or update result for this layer on real hardware is recorded here. Treat images as development builds.
- **Two Arches-HAL recipes exist.** `recipes-arches/arches-hal/arches-hal.bb` uses a fixed commit; `recipes-core/arches-hal/arches-hal_git.bb` follows the latest one.

## Requirements

| Item | Value |
|---|---|
| Yocto series | `scarthgap` |
| Layers needed | `core`, `tegra`, `openembedded-layer`, `networking-layer`, `swupdate` |
| Yocto machine | 11 Jetson Orin boards; see the Arches-OS README |
| Layer priority | 10 |

The names are the ones in `conf/layer.conf`. Arches-OS fetches all of these layers for you.

## Quick start

You need a Linux host with Docker, GNU Make, Git and curl. A Yocto build can take 100 GB of disk space or more and some hours.

```bash
git clone https://github.com/soccentric-arches/Arches-OS.git
cd Arches-OS
make setup
make build jetson-agx-orin-devkit
```

Find your card or disk with `lsblk`, then write the image to it. **This erases the device.**

```bash
make flash jetson-agx-orin-devkit DEVICE=/dev/sdX
```

To work on the layer itself, clone it:

```bash
git clone https://github.com/soccentric-arches/meta-arches.git
```

Arches-OS checks the layer out to `meta/meta-arches`, as set in its `kas/repos/meta-arches.yaml`. That file pins a commit: to build your own changes, change the commit there.

## Images

| Image | Use |
|---|---|
| `arches-image` | Base system with Arches-HAL and WebConfig; feature switches choose the rest |
| `arches-image-production` | For products: Arches-HAL and WebConfig, without Arches-Client |
| `arches-image-ivv` | Production plus Arches-Client, for verification and validation |

There are 20 more images for specific markets, such as `arches-image-robotics` and `arches-image-medical`. They are all in `recipes-core/images/`. They keep the validation client when `ARCHES_IVV` is `1`, and add compilers and debugging tools, so do not use them as they are for products.

Arches-OS builds the production and validation images by default.

### Logging in

The `arches` account has no usable password by default, and `root` is locked. Set one of the login variables below.

### Disk layout

- `wic/sdimage-jetson-agx-orin.wks`: AGX Orin boards, `mmcblk0`
- `wic/sdimage-jetson-orin-nvme.wks`: NVMe boards, `nvme0n1`
- `wic/sdimage-jetson-orin.wks`: SD card, `mmcblk1`

| Label | Size | Purpose |
|---|---|---|
| `boot` | 256 MiB | Kernel, device tree and boot files |
| `rootfs-a` | 8 GiB | System slot A |
| `rootfs-b` | 8 GiB | System slot B |
| `pst` | 3 GiB | Persistent device data |
| `home` | 512 MiB | User data, kept by updates |

## Updates

1. `pre-install.sh` finds the inactive slot.
2. SWUpdate checks the signature and writes the new system to that slot.
3. `post-install.sh` points `/boot/extlinux/extlinux.conf` at the new slot and marks the update as pending.
4. `swupdate-bootcheck` is meant to confirm the slot or go back after three tries. It does not run at present; see Status.

Build an update package with `make swu jetson-agx-orin-devkit` in Arches-OS. Its README explains signing keys. Never commit a private key.

## Configuration

Set these in the kas configuration or `local.conf`:

| Variable | Default | Purpose |
|---|---|---|
| `ARCHES_MIDDLEWARE`, `ARCHES_CLOUD`, `ARCHES_DEBUG`, `ARCHES_SDK_SUPPORT` | set by Arches-OS | `1` adds the matching package group |
| `ARCHES_INSTRUMENTATION`, `ARCHES_IVV` | set by Arches-OS | `1` adds Instrumentation or Arches-Client |
| `ARCHES_USER_PASSWORD_HASH` | locked | Password hash for the `arches` account |
| `ARCHES_SSH_AUTHORIZED_KEYS` | empty | SSH public keys for the `arches` account |
| `ARCHES_SECURE_BOOT` | `0` | `1` requires `ARCHES_SWUPDATE_PUBLIC_KEY` |
| `ARCHES_SWUPDATE_PUBLIC_KEY` | empty | Public key file used to check updates |
| `ARCHES_DEV_BUILD` | off | `1` takes the latest Instrumentation commit |

WebConfig listens on port 8443. Change this in `recipes-core/webconfig/files/webconfigd.env`.

Wi-Fi is not configured by default. Add your network in `recipes-connectivity/arches-connectivity/files/wpa_supplicant-wlan0.conf`.

## Commands

These run in this repository:

| Command | Purpose |
|---|---|
| `make help` | List the targets |
| `make ci` | Run `bootstrap.sh`, which runs the stages in `.basecamp.yml` |

`make build`, `make clean`, `make setup`, `make test` and `make lint` only print a message.

## Testing

This layer has no automated tests. Build an image in Arches-OS, then check boot, login, network, update and rollback on your board.

## Repository layout

| Path | Contents |
|---|---|
| `conf/` | Layer configuration |
| `recipes-apps/` | WebConfig and application recipes |
| `recipes-arches/` | Arches-HAL and Arches-Client |
| `recipes-bsp/` | Board support, HAL and client recipes |
| `recipes-connectivity/` | Network setup |
| `recipes-core/` | Images, package groups and system services |
| `recipes-devtools/` | Build tool recipes |
| `recipes-extended/` | Changes to extended system packages |
| `recipes-kernel/` | Kernel settings and patches |
| `recipes-support/` | Support libraries and SWUpdate build settings |
| `recipes-swupdate/` | Update configuration and boot checks for the device |
| `swupdate/` | Update package description and install scripts |
| `wic/` | Disk layouts |
| `docs/` | Overview, getting started, system diagram |

## How it fits

![How meta-arches fits in](docs/diagrams/system.drawio.svg)

Arches-OS includes this layer. Its recipes build Arches-HAL, Arches-Client and Arches-Instrumentation, and package Arches-Configuration from release tarballs.

## Documentation

- [Overview](docs/overview.md)
- [Getting started](docs/getting-started.md)
- [Changelog](CHANGELOG.md)

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Report security problems as described in [SECURITY.md](SECURITY.md).

## License

Dual licensed: AGPL-3.0-only ([LICENSE](LICENSE)) or a [proprietary license](LICENSE-PROPRIETARY.md). Third-party code keeps its own license.
