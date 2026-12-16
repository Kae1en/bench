/**
 * menu_widgets.cpp - See menu_widgets.h.
 */

#include "renderer/menu_widgets.h"

#include <algorithm>
#include <cmath>
#include <cstdio>
#include <cstdlib>

namespace bench::menu {

namespace {

/// The red of the app's destructive actions is also the fill of their pill, much fainter.
constexpr float kDangerFillAlpha = 0.18f;
constexpr float kDangerFillPressedAlpha = 0.34f;

/// The accent as a faint fill, resting and pressed.
constexpr float kTintedFillAlpha = 0.22f;
constexpr float kTintedFillPressedAlpha = 0.38f;

/// How far the label may shrink to fit a narrow button before it is cut off instead.
constexpr float kLeastLabelScale = 0.75f;

/// The space, in font heights, kept between a pill's end and its label.
constexpr float kPillPaddingEm = 0.9f;

// How a slider is laid out, in font heights.
constexpr float kStripEm = 2.2f;         ///< The height a finger can drag in: far more than the thumb, so it is easy to hit.
constexpr float kThumbRadiusEm = 0.78f;
constexpr float kTrackEm = 0.38f;
constexpr float kNameGapEm = 0.12f;      ///< Between the line with the name and the strip under it.
constexpr float kValueGapEm = 0.8f;      ///< The least between a long name and the value.
constexpr float kHaloScale = 1.9f;       ///< The glow round the thumb while a finger holds it, against the thumb's size.
constexpr float kHaloAlpha = 0.22f;

// How a card and what goes with it are laid out, in font heights.
constexpr float kCardPaddingEm = 0.8f;
constexpr float kCardRoundingEm = 0.65f;
constexpr float kDividerRiseEm = 0.1f;   ///< How far under the row above the line is drawn.
constexpr float kDividerRoomEm = 0.2f;   ///< The room the line takes between two rows, besides the usual space.
constexpr float kFootnoteScale = 0.86f;
constexpr float kFootnoteGapEm = 0.1f;   ///< Between a card and the note under it.

/// The card being drawn, if any: where it starts and how wide it is. Cards do not nest, so one is enough.
struct Card {
    bool open = false;
    ImDrawListSplitter splitter;   ///< Puts the panel behind what is drawn in it, though it is only known how tall it is at the end.
    ImVec2 topLeft;
    float width = 0.0f;
    float padding = 0.0f;
};
Card g_card;


ImVec4 scaled(const ImVec4& colour, float factor) {
    return ImVec4(std::min(1.0f, colour.x * factor), std::min(1.0f, colour.y * factor), std::min(1.0f, colour.z * factor), colour.w);
}

/// Rounds `value` to the decimals that the printf format shows, so that what is kept is what is displayed.
float roundedToFormat(float value, const char* format) {
    char text[32];
    std::snprintf(text, sizeof(text), format, static_cast<double>(value));
    return std::strtof(text, nullptr);
}

/// Draws the name at the left of a line and the value, dimmer, at its right. A name too long for the room is cut off before the value.
void drawNameAndValue(const ImVec2& at, float width, const char* name, const char* valueText) {
    ImDrawList* list = ImGui::GetWindowDrawList();
    ImFont* font = ImGui::GetFont();
    const float size = ImGui::GetFontSize();
    const float valueWidth = ImGui::CalcTextSize(valueText).x;
    list->AddText(font, size, ImVec2(at.x + width - valueWidth, at.y), ImGui::GetColorU32(ImGuiCol_TextDisabled), valueText);
    const float room = width - valueWidth - kValueGapEm * size;
    const ImVec4 clip(at.x, at.y, at.x + room, at.y + size + 2.0f);
    list->AddText(font, size, at, ImGui::GetColorU32(ImGuiCol_Text), name, nullptr, 0.0f, &clip);
}

/// Moves the cursor up from the usual space under a line of text to the smaller gap between a name and the control it belongs to.
void tuckUnderName() {
    ImGui::SetCursorPosY(ImGui::GetCursorPosY() - ImGui::GetStyle().ItemSpacing.y + kNameGapEm * ImGui::GetFontSize());
}

/// Leaves room for the line with a slider's name and value and puts the cursor where the strip under it starts. Returns where the line is.
ImVec2 reserveNameLine(float width) {
    const ImVec2 at = ImGui::GetCursorScreenPos();
    ImGui::Dummy(ImVec2(width, ImGui::GetTextLineHeight()));
    tuckUnderName();
    return at;
}

/**
 * The strip a finger drags: draws the track and a neon diamond thumb at `ratio` (0 to 1) and, while a finger is
 * down on it, moves `ratio` to the finger. Returns true when the finger moved it.
 */
bool dragStrip(float width, float* ratio) {
    const float font = ImGui::GetFontSize();
    const float radius = kThumbRadiusEm * font;
    const ImVec2 size(width, kStripEm * font);
    const ImVec2 origin = ImGui::GetCursorScreenPos();
    ImGui::InvisibleButton("##strip", size);
    const bool held = ImGui::IsItemActive();

    // The thumb's centre travels between one radius from each end, so the thumb never leaves the strip.
    const float travelStart = origin.x + radius;
    const float travel = std::max(1.0f, size.x - 2.0f * radius);
    bool moved = false;
    if (held) {
        const float target = std::clamp((ImGui::GetIO().MousePos.x - travelStart) / travel, 0.0f, 1.0f);
        moved = target != *ratio;
        *ratio = target;
    }

    ImDrawList* list = ImGui::GetWindowDrawList();
    const float middle = origin.y + 0.5f * size.y;
    const float halfTrack = 0.5f * kTrackEm * font;
    const float thumbX = travelStart + *ratio * travel;
    const ImU32 accent = ImGui::GetColorU32(ImGuiCol_SliderGrab);
    list->AddRectFilled(ImVec2(origin.x, middle - halfTrack), ImVec2(origin.x + size.x, middle + halfTrack),
                        ImGui::GetColorU32(ImGuiCol_FrameBgHovered), halfTrack);
    list->AddRectFilled(ImVec2(origin.x, middle - halfTrack), ImVec2(thumbX, middle + halfTrack), accent, halfTrack);

    // The thumb is a neon diamond with a white edge, matching the sliders on the app's own screens.
    auto diamond = [&](float cx, float cy, float r, ImU32 colour) {
        const ImVec2 points[4] = {ImVec2(cx, cy - r), ImVec2(cx + r, cy), ImVec2(cx, cy + r), ImVec2(cx - r, cy)};
        list->AddConvexPolyFilled(points, 4, colour);
    };
    if (held) {
        diamond(thumbX, middle, kHaloScale * radius, ImGui::GetColorU32(ImGuiCol_SliderGrab, kHaloAlpha));
    }
    diamond(thumbX, middle, radius, accent);
    const ImVec2 thumbEdge[4] = {ImVec2(thumbX, middle - radius), ImVec2(thumbX + radius, middle),
                                 ImVec2(thumbX, middle + radius), ImVec2(thumbX - radius, middle)};
    list->AddPolyline(thumbEdge, 4, IM_COL32(255, 255, 255, 235), ImDrawFlags_Closed, 1.5f);
    return moved;
}

}  // namespace

bool PillButton(const char* label, const ImVec2& size, PillStyle style) {
    const ImGuiStyle& theme = ImGui::GetStyle();
    const ImVec2 origin = ImGui::GetCursorScreenPos();
    ImGui::PushID(label);
    const bool tapped = ImGui::InvisibleButton("##pill", size);
    ImGui::PopID();
    const bool held = ImGui::IsItemActive();
    const bool hovered = ImGui::IsItemHovered();

    const ImVec4 accent = theme.Colors[ImGuiCol_SliderGrab];   // the accent colour
    ImVec4 fill;
    ImVec4 edge;
    ImVec4 text;
    if (style == PillStyle::kPrimary) {
        fill = held ? scaled(accent, 0.82f) : hovered ? theme.Colors[ImGuiCol_ButtonHovered] : accent;
        edge = ImVec4(1.0f, 1.0f, 1.0f, 0.30f);
        text = theme.Colors[ImGuiCol_WindowBg];   // the dark of the window reads on the accent
        text.w = 1.0f;
    } else if (style == PillStyle::kTinted) {
        fill = ImVec4(accent.x, accent.y, accent.z, held ? kTintedFillPressedAlpha : kTintedFillAlpha);
        edge = ImVec4(accent.x, accent.y, accent.z, 0.60f);
        text = accent;
    } else {
        fill = ImVec4(kDangerColour.x, kDangerColour.y, kDangerColour.z, held ? kDangerFillPressedAlpha : kDangerFillAlpha);
        edge = ImVec4(kDangerColour.x, kDangerColour.y, kDangerColour.z, 0.60f);
        text = kDangerColour;
    }

    // A label that is too long for the button is drawn smaller rather than cut off.
    const float baseSize = theme.FontSizeBase;
    const float room = size.x - 2.0f * kPillPaddingEm * baseSize;
    const float labelWidth = ImGui::CalcTextSize(label).x;
    const float scale = labelWidth > room && labelWidth > 0.0f ? std::max(kLeastLabelScale, room / labelWidth) : 1.0f;

    // Cut corners at the top-left and the bottom-right, the shape the app's panels and buttons share.
    const float cut = std::min(size.y * 0.38f, size.x * 0.20f);
    const ImVec2 points[6] = {
        ImVec2(origin.x + cut, origin.y), ImVec2(origin.x + size.x, origin.y),
        ImVec2(origin.x + size.x, origin.y + size.y - cut), ImVec2(origin.x + size.x - cut, origin.y + size.y),
        ImVec2(origin.x, origin.y + size.y), ImVec2(origin.x, origin.y + cut),
    };
    ImDrawList* list = ImGui::GetWindowDrawList();
    list->AddConvexPolyFilled(points, 6, ImGui::GetColorU32(fill));
    list->AddPolyline(points, 6, ImGui::GetColorU32(edge), ImDrawFlags_Closed, 1.0f);

    ImFont* font = ImGui::GetFont();
    const float fontSize = baseSize * scale;
    const ImVec2 labelSize = font->CalcTextSizeA(fontSize, size.x, 0.0f, label, nullptr, nullptr);
    const ImVec2 at(std::nearbyint(origin.x + 0.5f * (size.x - labelSize.x)),
                    std::nearbyint(origin.y + 0.5f * (size.y - labelSize.y)));
    list->AddText(font, fontSize, at, ImGui::GetColorU32(text), label);
    return tapped;
}

bool Slider(const char* label, float* value, float min, float max, const char* valueFormat) {
    const float width = ContentWidth();
    const ImVec2 line = reserveNameLine(width);
    float ratio = max > min ? std::clamp((*value - min) / (max - min), 0.0f, 1.0f) : 0.0f;
    ImGui::PushID(label);
    const bool moved = dragStrip(width, &ratio);
    ImGui::PopID();

    bool changed = false;
    if (moved) {
        const float next = roundedToFormat(min + ratio * (max - min), valueFormat);
        changed = next != *value;
        *value = next;
    }
    char text[32];
    std::snprintf(text, sizeof(text), valueFormat, static_cast<double>(*value));
    drawNameAndValue(line, width, label, text);   // after the strip, so that the value shown is the new one
    return changed;
}

bool SliderInt(const char* label, int* value, int min, int max, const char* valueFormat) {
    const float width = ContentWidth();
    const ImVec2 line = reserveNameLine(width);
    float ratio = max > min ? std::clamp(static_cast<float>(*value - min) / static_cast<float>(max - min), 0.0f, 1.0f) : 0.0f;
    ImGui::PushID(label);
    const bool moved = dragStrip(width, &ratio);
    ImGui::PopID();

    bool changed = false;
    if (moved) {
        const int next = min + static_cast<int>(std::lround(ratio * static_cast<float>(max - min)));
        changed = next != *value;
        *value = next;
    }
    char text[32];
    std::snprintf(text, sizeof(text), valueFormat, *value);
    drawNameAndValue(line, width, label, text);
    return changed;
}

bool Choice(const char* label, int* selected, const char* const* options, int count) {
    ImGui::TextUnformatted(label);
    tuckUnderName();
    ImGui::SetNextItemWidth(ContentWidth());
    ImGui::PushID(label);
    const bool changed = ImGui::Combo("##choice", selected, options, count);
    ImGui::PopID();
    return changed;
}

float ContentWidth() {
    if (!g_card.open) {
        return ImGui::GetContentRegionAvail().x;
    }
    return g_card.topLeft.x + g_card.width - g_card.padding - ImGui::GetCursorScreenPos().x;
}

void BeginCard() {
    const float font = ImGui::GetFontSize();
    g_card.padding = kCardPaddingEm * font;
    g_card.topLeft = ImGui::GetCursorScreenPos();
    g_card.width = ImGui::GetContentRegionAvail().x;
    g_card.open = true;

    // What goes in the card is drawn on channel 1, in front of the panel, which is drawn last on channel 0.
    ImDrawList* list = ImGui::GetWindowDrawList();
    g_card.splitter.Split(list, 2);
    g_card.splitter.SetCurrentChannel(list, 1);
    ImGui::SetCursorScreenPos(ImVec2(g_card.topLeft.x + g_card.padding, g_card.topLeft.y + g_card.padding));
    ImGui::BeginGroup();
}

void EndCard() {
    ImGui::EndGroup();
    const float bottom = ImGui::GetItemRectMax().y + g_card.padding;

    ImDrawList* list = ImGui::GetWindowDrawList();
    g_card.splitter.SetCurrentChannel(list, 0);
    const float rounding = kCardRoundingEm * ImGui::GetFontSize();
    const ImVec2 bottomRight(g_card.topLeft.x + g_card.width, bottom);
    list->AddRectFilled(g_card.topLeft, bottomRight, ImGui::GetColorU32(ImGuiCol_PopupBg), rounding);
    list->AddRect(g_card.topLeft, bottomRight, ImGui::GetColorU32(ImGuiCol_Border), rounding, 0, 1.0f);
    const float bar = std::max(2.0f, 0.05f * ImGui::GetFontSize());
    list->AddRectFilled(ImVec2(g_card.topLeft.x, g_card.topLeft.y + rounding),
                        ImVec2(g_card.topLeft.x + bar, bottom - rounding), ImGui::GetColorU32(ImGuiCol_SliderGrab));
    g_card.splitter.Merge(list);
    g_card.open = false;

    // Tells the layout where the card ends; the next control comes the usual space under it.
    ImGui::SetCursorScreenPos(ImVec2(g_card.topLeft.x, bottom));
    ImGui::Dummy(ImVec2(g_card.width, 0.0f));
}

void Divider() {
    const float font = ImGui::GetFontSize();
    const ImVec2 at = ImGui::GetCursorScreenPos();
    const float right = g_card.open ? g_card.topLeft.x + g_card.width : at.x + ImGui::GetContentRegionAvail().x;
    const float y = at.y + kDividerRiseEm * font;
    ImGui::GetWindowDrawList()->AddLine(ImVec2(at.x, y), ImVec2(right, y), ImGui::GetColorU32(ImGuiCol_Separator));
    ImGui::Dummy(ImVec2(0.0f, kDividerRoomEm * font));
}

void Footnote(const char* text) {
    const ImGuiStyle& style = ImGui::GetStyle();
    const float indent = kCardPaddingEm * ImGui::GetFontSize();
    ImGui::SetCursorPosY(ImGui::GetCursorPosY() - style.ItemSpacing.y + kFootnoteGapEm * ImGui::GetFontSize());
    ImGui::SetCursorPosX(ImGui::GetCursorPosX() + indent);
    ImGui::PushStyleColor(ImGuiCol_Text, style.Colors[ImGuiCol_TextDisabled]);
    ImGui::PushFont(nullptr, style.FontSizeBase * kFootnoteScale);
    ImGui::PushTextWrapPos(ImGui::GetCursorPosX() + ContentWidth() - indent);
    ImGui::TextUnformatted(text);
    ImGui::PopTextWrapPos();
    ImGui::PopFont();
    ImGui::PopStyleColor();
}

}  // namespace bench::menu
