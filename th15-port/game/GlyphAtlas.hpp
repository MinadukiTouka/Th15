#pragma once
#include "TextureImage.hpp"
#include <array>
#include <string>
#include <unordered_map>
namespace th15 {
class GlyphAtlas {
    std::array<std::vector<u8>,13> fonts;
    std::vector<u8> encoding,blend;
    // false = CP932 (original); true = GBK (Simplified-Chinese diff pack).
    // The raw 16-bit code -> Unicode table is delivered by the font baker.
    bool gbk=false;
    // Coverage is immutable after loading; reuse it for all outline passes.
    std::array<std::unordered_map<u32,std::vector<u8>>,13> decoded;
public:
    bool load(u32 slot,const u8*,u32);
    void set_encoding(bool simplified_chinese){gbk=simplified_chinese;}
    bool ready()const;
    // color is the original COLORREF ordering; destination is ARGB4444.
    bool draw(TextureImage&,i32 x,i32 y,u32 font,u32 color,const std::string&);
};
}
