cmake_minimum_required(VERSION 3.22.1)
project(llama-android)

set(LLAMA_CPP_DIR ${CMAKE_SOURCE_DIR}/../../../../../../llama.cpp)

set(BUILD_SHARED_LIBS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TESTS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_SERVER OFF CACHE BOOL "" FORCE)
set(GGML_OPENMP OFF CACHE BOOL "" FORCE)

add_subdirectory(${LLAMA_CPP_DIR} llama.cpp)

add_library(llama-jni SHARED llama-jni.cpp)

target_link_libraries(llama-jni
    llama
    common
    log
)

target_include_directories(llama-jni PRIVATE
    ${LLAMA_CPP_DIR}/include
    ${LLAMA_CPP_DIR}/common
)
