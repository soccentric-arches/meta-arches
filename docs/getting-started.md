# Getting started with meta-arches

## Prerequisites

- A Yocto build, normally through Arches-OS.

## Build

Not applicable: `make build` is a deliberate no-op. Build images from Arches-OS with `make build`.

## Run

Not applicable: this is a layer, not a program.

## Test

Not applicable: there are no tests in this repository.

## Troubleshooting

- `recipes-core/webconfig` expects `webconfigd` tarballs produced by `make release-artifacts` in Arches-Configuration; that script is not in the current checkout.
