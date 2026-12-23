#include "GraphicsDevice.hpp"
#include "Language.hpp"
#include "Platform.hpp"
#define STB_IMAGE_IMPLEMENTATION
#define STBI_ONLY_PNG
#define STBI_NO_STDIO
#define STBI_MAX_DIMENSIONS 4096
#include "../portable/sdl/third_party/stb_image.h"
#include <algorithm>
#include <unordered_set>
namespace th15::sdl {
namespace {
// Convert an RGBA region from a translated PNG slice into the same packed
// pixel layout as the embedded ANM texture it replaces. The formats observed
// in the supplied zh-CN pack are exactly 1 (BGRA8), 3 (RGB565), 5 (ARGB4444).
bool override_pixels(const AnmTexture& base,const unsigned char* rgba,u32 png_width,u32 png_height,u32 left,u32 width,std::vector<u8>& out){
    const u32 w=base.pixel_width,h=base.pixel_height;
    if(!w||!h||!width||width!=w||h!=png_height||left+width>png_width)return false;
    const u32 channels=base.pixel_format==1?4:base.pixel_format==3||base.pixel_format==5?2:0;
    if(!channels)return false;
    out.resize(size_t(w)*h*channels);
    for(u32 y=0;y<h;++y)for(u32 x=0;x<w;++x){
        const unsigned char* s=rgba+(size_t(y)*png_width+left+x)*4;const u32 r=s[0],g=s[1],b=s[2],a=s[3];unsigned char* d=out.data()+(size_t(y)*w+x)*channels;
        if(base.pixel_format==1){d[0]=b;d[1]=g;d[2]=r;d[3]=a;}
        else {
            const u16 value=base.pixel_format==5
                ?u16(((a>>4)<<12)|((r>>4)<<8)|((g>>4)<<4)|(b>>4))
                :u16(((r>>3)<<11)|((g>>2)<<5)|(b>>3));
            d[0]=u8(value);d[1]=u8(value>>8);
        }
    }
    return true;
}
}

void localize_anm_textures(AnmResource& file){
    if(host::current_language()==host::GameLanguage::Japanese)return;
    const std::string root=host::paths().data+"/patches/"+host::language_code()+"/data/";
    if(!host::exists(root))return;
    std::unordered_set<std::string> done;
    for(const auto& first:file.textures){
        if(first.kind!=AnmTexture::Kind::Embedded||first.name.empty()||!done.insert(first.name).second)continue;
        // The authorized beauty archive replaces these two complete artwork
        // layers. Chinese patch PNGs for them are re-baked from the original
        // art and would overwrite the author's loading screen and right-side
        // front panel even though the beauty switch is ON. English patch PNGs
        // collide with the same two compatible textures. Keep the beauty
        // pixels for these conflicts in either language; other UI/text
        // overrides (including title labels) still apply normally.
        if(host::beautification_enabled()&&
           (first.name=="loading/sig1280.png"||first.name=="front/front00.png")){
            host::log("i18n: keeping beautified texture %s",first.name.c_str());continue;
        }
        const std::string path=root+first.name;if(!host::exists(path))continue;
        std::vector<u8> png;if(!host::read_file(path,png,64*1024*1024)){host::log("i18n: cannot read texture override %s",first.name.c_str());continue;}
        int width=0,height=0,channels=0;auto* rgba=stbi_load_from_memory(png.data(),int(png.size()),&width,&height,&channels,4);
        if(!rgba){host::log("i18n: invalid texture override %s: %s",first.name.c_str(),stbi_failure_reason());continue;}
        std::vector<size_t> group,flat;u32 total_width=0;bool stripes=true;
        for(size_t i=0;i<file.textures.size();++i){const auto& t=file.textures[i];if(t.kind!=AnmTexture::Kind::Embedded||t.name!=first.name)continue;
            flat.push_back(i);total_width+=t.pixel_width;if(t.pixel_height!=u32(height))stripes=false;
        }
        // Only horizontal stripes (sum of widths, one common height) or a
        // same-size single texture are accepted. Anything else safely falls
        // back to the original Japanese texture.
        if(!(stripes&&int(total_width)==width)){host::log("i18n: texture override %s uses an unsupported atlas layout; base kept",first.name.c_str());stbi_image_free(rgba);continue;}
        std::vector<std::vector<u8>> converted;converted.reserve(flat.size());u32 offset=0;bool ok=true;
        for(size_t index:flat){std::vector<u8> pixels;if(!override_pixels(file.textures[index],rgba,u32(width),u32(height),offset,file.textures[index].pixel_width,pixels)){ok=false;break;}converted.push_back(std::move(pixels));offset+=file.textures[index].pixel_width;}
        stbi_image_free(rgba);
        if(!ok){host::log("i18n: texture override %s pixel format not supported; base kept",first.name.c_str());continue;}
        for(size_t n=0;n<flat.size();++n)file.textures[flat[n]].pixels=std::move(converted[n]);
        host::log("i18n: %s texture %s (%u slices)",host::language_code(),first.name.c_str(),unsigned(flat.size()));
    }
}

bool GraphicsDevice::clear_image(u32 handle){auto* target=pixels(handle);if(!target||target->pixels.empty()){error="Image upload surface unavailable";return false;}backend.flush();std::fill(target->pixels.begin(),target->pixels.end(),u8(0));changed(handle);return true;}
bool GraphicsDevice::upload_png(u32 handle,const u8* bytes,u32 size){auto* target=pixels(handle);if(!target||!bytes||!size||size>64*1024*1024){error="Invalid image upload";return false;}i32 width=0,height=0,channels=0;auto* rgba=stbi_load_from_memory(bytes,i32(size),&width,&height,&channels,4);if(!rgba){error=stbi_failure_reason();return false;}
 // BGRA and ARGB4444 image targets need only one final image allocation. Preserve
 // the original top-left crop and transparent padding without an intermediate
 // ANM pixel vector followed by another full TextureImage copy.
 if(target->format==touhou::graphics::PixelFormat::Bgra8||target->format==touhou::graphics::PixelFormat::Argb4444){
  TextureImage next;next.width=target->width;next.height=target->height;const u32 stride=target->format==touhou::graphics::PixelFormat::Bgra8?4:2;next.pitch=next.width*stride;next.packed_format=target->packed_format;next.format=target->format;next.pixels.resize(size_t(next.pitch)*next.height,0);
  const u32 w=std::min<u32>(width,next.width),h=std::min<u32>(height,next.height);
  for(u32 y=0;y<h;y++)for(u32 x=0;x<w;x++){const auto* from=rgba+(size_t(y)*width+x)*4;auto* to=next.pixels.data()+size_t(y)*next.pitch+x*stride;if(stride==4){to[0]=from[2];to[1]=from[1];to[2]=from[0];to[3]=from[3];}else{const u16 value=u16(((u32(from[2])*15+127)/255)|((u32(from[1])*15+127)/255)<<4|((u32(from[0])*15+127)/255)<<8|((u32(from[3])*15+127)/255)<<12);std::memcpy(to,&value,2);}}
  stbi_image_free(rgba);backend.flush();*target=std::move(next);changed(handle);return true;
 }
 // Original no-filter image uploads copy the top-left source region; oversized
 // manual PNGs are cropped to their 768x1024 atlas, rather than rescaled.
 AnmTexture image;image.width=target->width;image.height=target->height;image.format=target->packed_format;image.pixel_format=1;image.pixel_width=std::min<u32>(width,target->width);image.pixel_height=std::min<u32>(height,target->height);image.pixels.resize(size_t(image.pixel_width)*image.pixel_height*4);
 for(u32 y=0;y<image.pixel_height;y++)for(u32 x=0;x<image.pixel_width;x++){const u32 from=(y*u32(width)+x)*4,to=(y*u32(image.pixel_width)+x)*4;image.pixels[to]=rgba[from+2];image.pixels[to+1]=rgba[from+1];image.pixels[to+2]=rgba[from];image.pixels[to+3]=rgba[from+3];}stbi_image_free(rgba);TextureImage next;if(!next.load(image)){error="Unable to convert image upload";return false;}backend.flush();*target=std::move(next);changed(handle);return true;}
}
