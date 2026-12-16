import pathlib
import sys
import lief

__author__ = "carunodev @stfu"

core = pathlib.Path(sys.argv[1])
binary = lief.parse(str(core))
symbol = binary.get_dynamic_symbol("getentropy")
if not symbol or not symbol.imported:
    raise RuntimeError("Unexpected QtCore imports")
symbol.symbol_version.value = 1
binary.add_library("libentropy.so")
patched = core.with_suffix(".patched")
binary.write(str(patched))
if "libentropy.so" not in lief.parse(str(patched)).libraries:
    raise RuntimeError("Missing entropy dependency")
patched.replace(core)
