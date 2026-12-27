// Device host: paths, files and logging shared by Switch and Android.
#pragma once
#include "../game/Types.hpp"
#include <string>
#include <vector>

namespace th15::host {
// Game data folder (th15.dat, thbgm.dat, msgothic.ttc) and save folder. On Switch
// both are the folder the NRO lives in (sdmc:/switch/touhou/touhou15 by default), the
// same layout as the other Saekaze ports. Saves sit next to the data like the
// PC release: scoreth15.dat, th15.cfg, replay/, autosave/, snapshot/.
struct Paths {
#ifdef __ANDROID__
    std::string data="th15";
    std::string save="th15";
#else
    std::string data="sdmc:/switch/touhou/touhou15";
    std::string save="sdmc:/switch/touhou/touhou15";
#endif
    std::string data_file(const char* name)const{return data+"/"+name;}
    std::string save_file(const char* name)const{return save+"/"+name;}
};
Paths& paths();
void locate_data(int argc,char** argv);
// Selected before ApplicationState::initialize by the Android host. When true
// the game reads the bundled third-party beautification archive; saves, fonts
// and language diff overlays keep their normal locations.
bool beautification_enabled();
void set_beautification_enabled(bool enabled);

void log(const char* fmt,...);
bool exists(const std::string& path);
bool make_directory(const std::string& path);
bool read_file(const std::string& path,std::vector<u8>& data,u64 limit);
// Writes through a temporary file and renames, like the upstream IDBFS path.
bool write_file(const std::string& path,const u8* data,size_t size);
inline bool write_file(const std::string& path,const std::vector<u8>& data){return write_file(path,data.data(),data.size());}
double seconds();
// Best-effort: after stage-owned allocations are destroyed, ask the platform
// allocator to return its free pages. Never relied upon for correctness.
void release_unused_heap();
}
