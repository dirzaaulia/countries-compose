import os
from PIL import Image, ImageDraw, ImageFont, ImageFilter

# ---------------------------------------------------------------------------
# Shared helpers
# ---------------------------------------------------------------------------

FONT_BOLD = "C:/Windows/Fonts/segoeuib.ttf"
FONT_SEMIBOLD = "C:/Windows/Fonts/seguisb.ttf"
FONT_REGULAR = "C:/Windows/Fonts/segoeui.ttf"

TERRA_BLUE = (56, 189, 248)   # #38BDF8  primary accent

UPLOADED = (
    "C:/Users/ASUS/.gemini/antigravity/brain/"
    "bafaec1a-072d-4d41-92b8-c7b32fdff679/.user_uploaded/"
)

PROJECT_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

PLAY_ROOT = os.path.join(
    PROJECT_ROOT,
    "androidApp/src/main/play/listings",
)

ICON_PATH = os.path.join(
    PLAY_ROOT, "en-US/graphics/icon/1.png"
)

# Raw device screenshots (ordered: slide 1 → 5)
RAW = [
    UPLOADED + "media_1792514968672_7e4f40d1.png",  # 1 Earth telemetry sheet
    UPLOADED + "media_1792514968672_5c29c41d.png",  # 2 Solar System overview
    UPLOADED + "media_1792514968681_6a21748d.png",  # 3 Mars globe
    UPLOADED + "media_1792514968703_1277b0d8.png",  # 4 Moon globe
    UPLOADED + "media_1792514968721_6983254d.png",  # 5 Earth + satellites
]


def create_rounded_mask(size, radius):
    mask = Image.new("L", size, 0)
    draw = ImageDraw.Draw(mask)
    draw.rounded_rectangle([(0, 0), size], radius=radius, fill=255)
    return mask


# ---------------------------------------------------------------------------
# Phone Screenshot Banner  (1080 x 2400)
# ---------------------------------------------------------------------------

def generate_banner(
    raw_screenshot_path: str,
    output_path: str,
    badge_text: str,
    headline_text: str,
    subtext: str,
    badge_color: tuple = TERRA_BLUE,
):
    CW, CH = 1080, 2400

    # 1. Base gradient: #050508 → #0B0C13
    base = Image.new("RGBA", (CW, CH), (5, 5, 8, 255))
    draw = ImageDraw.Draw(base)
    for y in range(CH):
        t = y / CH
        draw.line(
            [(0, y), (CW, y)],
            fill=(
                int(5 + 6 * t),
                int(5 + 7 * t),
                int(8 + 11 * t),
                255,
            ),
        )

    # 2. Top ambient glow
    glow = Image.new("RGBA", (CW, CH), (0, 0, 0, 0))
    glow_draw = ImageDraw.Draw(glow)
    glow_draw.ellipse(
        [(CW // 2 - 380, -80), (CW // 2 + 380, 520)],
        fill=(*badge_color, 45),
    )
    glow = glow.filter(ImageFilter.GaussianBlur(110))
    base = Image.alpha_composite(base, glow)

    # 3. Fonts
    badge_font = ImageFont.truetype(FONT_BOLD, 26)
    title_font = ImageFont.truetype(FONT_BOLD, 60)
    sub_font = ImageFont.truetype(FONT_REGULAR, 32)

    # 4. Badge pill
    badge_bbox = badge_font.getbbox(badge_text)
    badge_w = badge_bbox[2] - badge_bbox[0]
    badge_h = badge_bbox[3] - badge_bbox[1]
    pad_x, pad_y = 28, 12
    box_w = badge_w + pad_x * 2
    box_h = badge_h + pad_y * 2
    badge_x = (CW - box_w) // 2
    badge_y = 110

    badge_layer = Image.new("RGBA", (CW, CH), (0, 0, 0, 0))
    badge_draw = ImageDraw.Draw(badge_layer)
    badge_draw.rounded_rectangle(
        [(badge_x, badge_y), (badge_x + box_w, badge_y + box_h)],
        radius=box_h // 2,
        fill=(*badge_color, 45),
        outline=(*badge_color, 190),
        width=2,
    )
    badge_draw.text(
        (badge_x + pad_x, badge_y + pad_y - badge_bbox[1] - 1),
        badge_text,
        font=badge_font,
        fill=(*badge_color, 255),
    )
    base = Image.alpha_composite(base, badge_layer)

    # 5. Headline + subtext
    text_layer = Image.new("RGBA", (CW, CH), (0, 0, 0, 0))
    text_draw = ImageDraw.Draw(text_layer)

    title_bbox = title_font.getbbox(headline_text)
    title_w = title_bbox[2] - title_bbox[0]
    title_x = (CW - title_w) // 2
    title_y = badge_y + box_h + 30
    text_draw.text(
        (title_x, title_y),
        headline_text,
        font=title_font,
        fill=(255, 255, 255, 255),
    )

    sub_bbox = sub_font.getbbox(subtext)
    sub_w = sub_bbox[2] - sub_bbox[0]
    sub_x = (CW - sub_w) // 2
    sub_y = title_y + 80
    text_draw.text(
        (sub_x, sub_y),
        subtext,
        font=sub_font,
        fill=(148, 163, 184, 255),
    )
    base = Image.alpha_composite(base, text_layer)

    # 6. Phone screenshot
    phone = Image.open(raw_screenshot_path).convert("RGBA")
    TW = 930
    TH = int(TW * phone.height / phone.width)
    phone_resized = phone.resize((TW, TH), Image.Resampling.LANCZOS)

    RADIUS = 52
    mask = create_rounded_mask((TW, TH), RADIUS)
    ui_x = (CW - TW) // 2
    ui_y = sub_y + 100

    shadow = Image.new("RGBA", (CW, CH), (0, 0, 0, 0))
    shadow_draw = ImageDraw.Draw(shadow)
    shadow_draw.rounded_rectangle(
        [(ui_x - 6, ui_y + 16), (ui_x + TW + 6, ui_y + TH + 24)],
        radius=RADIUS + 6,
        fill=(0, 0, 0, 220),
    )
    shadow = shadow.filter(ImageFilter.GaussianBlur(36))
    base = Image.alpha_composite(base, shadow)

    base.paste(phone_resized, (ui_x, ui_y), mask)

    stroke_layer = Image.new("RGBA", (CW, CH), (0, 0, 0, 0))
    stroke_draw = ImageDraw.Draw(stroke_layer)
    stroke_draw.rounded_rectangle(
        [(ui_x, ui_y), (ui_x + TW, ui_y + TH)],
        radius=RADIUS,
        outline=(255, 255, 255, 45),
        width=3,
    )
    base = Image.alpha_composite(base, stroke_layer)

    # 7. Save
    os.makedirs(os.path.dirname(output_path), exist_ok=True)
    base.convert("RGB").save(output_path, "PNG", quality=95)
    print(f"  Saved: {output_path}")


# ---------------------------------------------------------------------------
# Feature Graphic  (1024 x 500)
# ---------------------------------------------------------------------------

def generate_feature_graphic(locale: str):
    W, H = 1024, 500

    is_id = locale == "id"

    brand_title = "TERRA"
    subtitle = "Bumi 3D & Tata Surya" if is_id else "3D Earth & Solar System"
    desc_line = (
        "Jelajahi Bumi, tata surya, dan satelit langsung\ndari genggaman Anda."
        if is_id
        else "Explore Earth, the solar system, and live\nsatellite tracking in your pocket."
    )
    pills_row1 = [
        ("SOLAR SYSTEM", TERRA_BLUE),
        ("LIVE TRACKING", (16, 185, 129)),
    ]
    pills_row2 = [
        ("ISS + CSS + HST", (251, 191, 36)),
        ("NASA LANDMARKS", (168, 85, 247)),
    ]

    # 1. Base gradient
    base = Image.new("RGBA", (W, H), (5, 5, 8, 255))
    draw = ImageDraw.Draw(base)
    for y in range(H):
        t = y / H
        draw.line(
            [(0, y), (W, y)],
            fill=(int(5 + 7 * t), int(5 + 9 * t), int(8 + 14 * t), 255),
        )

    # 2. Ambient glow (right side)
    glow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    glow_draw = ImageDraw.Draw(glow)
    glow_draw.ellipse([(520, 20), (1020, 480)], fill=(*TERRA_BLUE, 40))
    glow_draw.ellipse([(660, 80), (960, 430)], fill=(56, 100, 248, 30))
    glow = glow.filter(ImageFilter.GaussianBlur(95))
    base = Image.alpha_composite(base, glow)

    # 3. Fonts
    title_font = ImageFont.truetype(FONT_BOLD, 56)
    sub_font = ImageFont.truetype(FONT_SEMIBOLD, 22)
    desc_font = ImageFont.truetype(FONT_REGULAR, 16)
    pill_font = ImageFont.truetype(FONT_BOLD, 13)

    text_layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    text_draw = ImageDraw.Draw(text_layer)

    LEFT = 56

    # App icon (68x68)
    if os.path.exists(ICON_PATH):
        icon_img = Image.open(ICON_PATH).convert("RGBA")
        icon_img = icon_img.resize((68, 68), Image.Resampling.LANCZOS)
        icon_mask = create_rounded_mask((68, 68), 18)
        base.paste(icon_img, (LEFT, 54), icon_mask)

        icon_stroke = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        is_draw = ImageDraw.Draw(icon_stroke)
        is_draw.rounded_rectangle(
            [(LEFT, 54), (LEFT + 68, 54 + 68)],
            radius=18,
            outline=(255, 255, 255, 60),
            width=2,
        )
        base = Image.alpha_composite(base, icon_stroke)

    # Brand title
    text_draw.text((LEFT, 146), brand_title, font=title_font, fill=(255, 255, 255, 255))

    # Subtitle
    text_draw.text((LEFT, 216), subtitle, font=sub_font, fill=(*TERRA_BLUE, 255))

    # Description
    text_draw.text(
        (LEFT, 254),
        desc_line,
        font=desc_font,
        fill=(148, 163, 184, 255),
        spacing=6,
    )

    # Feature pills
    def draw_pill_row(pills, y_pos):
        cur_x = LEFT
        for label, color in pills:
            bbox = pill_font.getbbox(label)
            pw = bbox[2] - bbox[0] + 28
            ph = 30
            text_draw.rounded_rectangle(
                [(cur_x, y_pos), (cur_x + pw, y_pos + ph)],
                radius=15,
                fill=(*color, 35),
                outline=(*color, 180),
                width=1,
            )
            dot_r = 3
            dot_y = y_pos + ph // 2
            text_draw.ellipse(
                [
                    (cur_x + 12 - dot_r, dot_y - dot_r),
                    (cur_x + 12 + dot_r, dot_y + dot_r),
                ],
                fill=(*color, 255),
            )
            text_draw.text(
                (cur_x + 22, y_pos + 6),
                label,
                font=pill_font,
                fill=(*color, 255),
            )
            cur_x += pw + 10

    draw_pill_row(pills_row1, 345)
    draw_pill_row(pills_row2, 388)

    base = Image.alpha_composite(base, text_layer)

    # 4. Phone mockups (right side)
    def render_phone(screenshot_path, target_width, pos_x, pos_y, shadow_blur=35):
        if not os.path.exists(screenshot_path):
            print(f"  WARNING: {screenshot_path} not found, skipping phone card")
            return
        phone = Image.open(screenshot_path).convert("RGBA")
        th = int(target_width * phone.height / phone.width)
        phone_resized = phone.resize((target_width, th), Image.Resampling.LANCZOS)

        radius = 28
        mask = create_rounded_mask((target_width, th), radius)

        shadow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        s_draw = ImageDraw.Draw(shadow)
        s_draw.rounded_rectangle(
            [(pos_x - 6, pos_y + 16), (pos_x + target_width + 6, pos_y + th + 26)],
            radius=radius + 6,
            fill=(0, 0, 0, 220),
        )
        shadow = shadow.filter(ImageFilter.GaussianBlur(shadow_blur))
        nonlocal base
        base = Image.alpha_composite(base, shadow)

        base.paste(phone_resized, (pos_x, pos_y), mask)

        bezel = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        b_draw = ImageDraw.Draw(bezel)
        b_draw.rounded_rectangle(
            [(pos_x, pos_y), (pos_x + target_width, pos_y + th)],
            radius=radius,
            outline=(255, 255, 255, 55),
            width=2,
        )
        base = Image.alpha_composite(base, bezel)

    # Back phone: Mars globe
    render_phone(RAW[2], target_width=210, pos_x=785, pos_y=55, shadow_blur=32)
    # Front phone: Earth + satellites
    render_phone(RAW[4], target_width=228, pos_x=550, pos_y=28, shadow_blur=42)

    # 5. Save
    out_dir = os.path.join(PLAY_ROOT, locale, "graphics/feature-graphic")
    os.makedirs(out_dir, exist_ok=True)
    out_path = os.path.join(out_dir, "1.png")
    base.convert("RGB").save(out_path, "PNG", quality=95)
    print(f"  Saved feature graphic [{locale}]: {out_path}")


# ---------------------------------------------------------------------------
# Slide definitions
# ---------------------------------------------------------------------------

SLIDES_EN = [
    {
        "badge": "SOLAR SYSTEM",
        "title": "Explore the Cosmos",
        "sub": "Tap any planet to reveal telemetry",
    },
    {
        "badge": "SOLAR SYSTEM",
        "title": "Our Solar System",
        "sub": "8 planets at your fingertips",
    },
    {
        "badge": "MARS EXPEDITION",
        "title": "Red Planet",
        "sub": "NASA landmarks & mission sites",
    },
    {
        "badge": "MOON EXPLORER",
        "title": "Lunar Surface",
        "sub": "Eclipse predictions & Apollo sites",
    },
    {
        "badge": "LIVE TRACKING",
        "title": "Satellite Fleet",
        "sub": "ISS, HST, TESS & more in real-time",
    },
]

SLIDES_ID = [
    {
        "badge": "TATA SURYA",
        "title": "Jelajahi Kosmos",
        "sub": "Ketuk planet untuk telemetri",
    },
    {
        "badge": "TATA SURYA",
        "title": "Tata Surya Kita",
        "sub": "8 planet di genggaman Anda",
    },
    {
        "badge": "EKSPEDISI MARS",
        "title": "Planet Merah",
        "sub": "Landmark NASA & situs misi",
    },
    {
        "badge": "PENJELAJAH BULAN",
        "title": "Permukaan Bulan",
        "sub": "Prediksi gerhana & situs Apollo",
    },
    {
        "badge": "PELACAKAN LANGSUNG",
        "title": "Armada Satelit",
        "sub": "ISS, HST, TESS & lebih banyak lagi",
    },
]


# ---------------------------------------------------------------------------
# Main
# ---------------------------------------------------------------------------

def generate_all():
    for locale, slides in [("en-US", SLIDES_EN), ("id", SLIDES_ID)]:
        print(f"\n--- Generating phone screenshots [{locale}] ---")
        out_dir = os.path.join(PLAY_ROOT, locale, "graphics/phone-screenshots")
        for idx, (slide, raw) in enumerate(zip(slides, RAW), start=1):
            if not os.path.exists(raw):
                print(f"  SKIP {raw} (not found)")
                continue
            generate_banner(
                raw_screenshot_path=raw,
                output_path=os.path.join(out_dir, f"{idx}.png"),
                badge_text=slide["badge"],
                headline_text=slide["title"],
                subtext=slide["sub"],
                badge_color=slide.get("color", TERRA_BLUE),
            )

    print("\n--- Generating feature graphics ---")
    generate_feature_graphic("en-US")
    generate_feature_graphic("id")

    print("\nAll assets generated successfully.")


if __name__ == "__main__":
    generate_all()
