# 16 KB page alignment for shared libraries (13.2.6).
#
# Recent Android devices use a 16 KB page size; a shared library linked with the older 4 KB
# assumption fails to load there. Include this from each vendored library's CMake build:
#
#   include(${CMAKE_CURRENT_LIST_DIR}/../../../build/toolchains/android-page-size.cmake)

if(ANDROID)
    string(APPEND CMAKE_SHARED_LINKER_FLAGS " -Wl,-z,max-page-size=16384")
    string(APPEND CMAKE_MODULE_LINKER_FLAGS " -Wl,-z,max-page-size=16384")
endif()
