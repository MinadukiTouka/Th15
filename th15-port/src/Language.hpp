#pragma once
#include "../game/Types.hpp"
// Process-wide language for this first-pass language pack implementation.
// The launcher selects it before the game thread starts; changing language
// requires leaving and reopening GameActivity so resources/fonts are rebuilt.
namespace th15::host {
enum class GameLanguage:u8 { Japanese=0,English=1,SimplifiedChinese=2 };
inline GameLanguage& language_state(){static GameLanguage value=GameLanguage::Japanese;return value;}
inline GameLanguage current_language(){return language_state();}
inline void set_language(GameLanguage value){language_state()=value;}
inline const char* language_code(GameLanguage value){
    return value==GameLanguage::English?"en":value==GameLanguage::SimplifiedChinese?"zh":"ja";
}
inline const char* language_code(){return language_code(current_language());}
inline bool uses_gbk(){return current_language()==GameLanguage::SimplifiedChinese;}
}
