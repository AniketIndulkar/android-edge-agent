cmake_minimum_required(VERSION 3.22.1)
project("edgeagent_llm")

# TODO: Link the LiteRT-LM C++ shared library here once available.
# Reference: https://developers.google.com/ai-edge/litert/inference
#
# Example integration steps:
# 1. Download the LiteRT-LM .so and headers for arm64-v8a.
# 2. Add an IMPORTED target:
#    add_library(litert_lm SHARED IMPORTED)
#    set_target_properties(litert_lm PROPERTIES
#        IMPORTED_LOCATION ${CMAKE_SOURCE_DIR}/libs/arm64-v8a/liblitert_lm.so)
# 3. Link against it:
#    target_link_libraries(edgeagent_llm litert_lm android log)

add_library(
    edgeagent_llm
    SHARED
    src/main/cpp/llm_bridge.cpp
)

find_library(log-lib log)

target_link_libraries(
    edgeagent_llm
    ${log-lib}
)
