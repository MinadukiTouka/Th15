#pragma once
#include "StageResource.hpp"
#include "AnmCamera.hpp"
namespace th15 {
// Camera/projection/viewport are constant for every stage instance visited in
// one draw pass. Precompute V*P*S once; an instance then only translates the
// row-vector result (world matrix is identity plus a translation).
struct StageVisibilityView {
    Vec3 eye{};
    Matrix4 viewProjectionScreen{};
};
StageVisibilityView stage_visibility_view(const AnmCamera&,const GraphicsViewport&)noexcept;
// Original background box corners and centre slices. The viewport describes
// projection; playfield_origin describes the independent logical clipping box.
bool stage_visible(const StageObject&,const Vec3& instance,const StageVisibilityView&,Vec2 playfield_origin,float distance_squared,std::array<Vec3,16>* projected=nullptr)noexcept;
// Compatibility entry point for callers that only need a one-off test.
bool stage_visible(const StageObject&,const Vec3& instance,const AnmCamera&,const GraphicsViewport&,Vec2 playfield_origin,float distance_squared,std::array<Vec3,16>* projected=nullptr)noexcept;
}
