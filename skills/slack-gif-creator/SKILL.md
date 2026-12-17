---
name: slack-gif-creator
description: Knowledge and approach for creating animated GIFs optimized for their destination (chat apps, emoji slots, social posts, web pages). Provides size constraints, animation concepts, and optimization strategy. Use when users request an animated GIF of any kind, including Slack GIFs.
license: Complete terms in LICENSE.txt
---

# GIF Creator

Knowledge and approach for creating animated GIFs sized and optimized for wherever they will be used.

> Adapted for Muse from anthropics/skills (slack-gif-creator) on 2026-11-22. What changed: the skill is generalized from Slack-only to GIF creation for any destination (Slack presets are kept as one target among several), and delivery runs through Muse's media and file tools. The original skill's bundled Python utilities were not copied; their design (a frame builder, validators, easing functions, frame helpers) is described below as an approach to implement in a small script written in the workspace at use time. The sizing, animation, and optimization know-how is unchanged.

## Destination Requirements

**Slack:**
- Emoji GIFs: 128x128 (recommended)
- Message GIFs: 480x480

**Other common targets:**
- Chat and messaging emoji generally: 128x128 to 320x320, small file size matters more than resolution
- Social and web posts: 480 to 720 px on the long edge, keep the file as small as the quality allows
- When the user names a destination, design to that destination's slot; when they do not, default to 480x480

**Parameters (any destination):**
- FPS: 10-30 (lower is smaller file size)
- Colors: 48-128 (fewer = smaller file size)
- Duration: Keep under 3 seconds for emoji GIFs; short loops travel best everywhere

## Core Workflow

Write a small Python script in the workspace implementing a builder pattern with PIL (Pillow):

1. **Create a builder**: a simple object or set of functions holding width, height, and fps, collecting frames in a list.
2. **Generate frames**: create each frame as a PIL Image and draw the animation with PIL primitives (see Drawing Graphics).
3. **Save with optimization**: quantize to the target color count, drop duplicate frames, and save as an optimized GIF (Pillow's `save(..., optimize=True)` with a shared palette, or imageio for assembly).

```python
from PIL import Image, ImageDraw

frames = []
width, height, fps = 128, 128, 10

for i in range(12):
    frame = Image.new('RGB', (width, height), (240, 248, 255))
    draw = ImageDraw.Draw(frame)

    # Draw your animation using PIL primitives
    # (circles, polygons, lines, etc.)

    frames.append(frame)

# Save with a shared quantized palette
frames[0].save(
    'output.gif',
    save_all=True,
    append_images=frames[1:],
    duration=int(1000 / fps),
    loop=0,
    optimize=True,
)
```

Deliver the finished GIF as a file through Muse's media and file tools so the user can save and reuse it anywhere.

## Drawing Graphics

### Working with User-Uploaded Images
If a user uploads an image, consider whether they want to:
- **Use it directly** (e.g., "animate this", "split this into frames")
- **Use it as inspiration** (e.g., "make something like this")

Load and work with images using PIL:
```python
from PIL import Image

uploaded = Image.open('file.png')
# Use directly, or just as reference for colors/style
```

### Drawing from Scratch
When drawing graphics from scratch, use PIL ImageDraw primitives:

```python
from PIL import ImageDraw

draw = ImageDraw.Draw(frame)

# Circles/ovals
draw.ellipse([x1, y1, x2, y2], fill=(r, g, b), outline=(r, g, b), width=3)

# Stars, triangles, any polygon
points = [(x1, y1), (x2, y2), (x3, y3), ...]
draw.polygon(points, fill=(r, g, b), outline=(r, g, b), width=3)

# Lines
draw.line([(x1, y1), (x2, y2)], fill=(r, g, b), width=5)

# Rectangles
draw.rectangle([x1, y1, x2, y2], fill=(r, g, b), outline=(r, g, b), width=3)
```

**Don't use:** Emoji fonts (unreliable across platforms) or assume pre-packaged graphics exist in this skill.

### Making Graphics Look Good

Graphics should look polished and creative, not basic. Here's how:

**Use thicker lines** - Always set `width=2` or higher for outlines and lines. Thin lines (width=1) look choppy and amateurish.

**Add visual depth**:
- Use gradients for backgrounds (`create_gradient_background`)
- Layer multiple shapes for complexity (e.g., a star with a smaller star inside)

**Make shapes more interesting**:
- Don't just draw a plain circle - add highlights, rings, or patterns
- Stars can have glows (draw larger, semi-transparent versions behind)
- Combine multiple shapes (stars + sparkles, circles + rings)

**Pay attention to colors**:
- Use vibrant, complementary colors
- Add contrast (dark outlines on light shapes, light outlines on dark shapes)
- Consider the overall composition

**For complex shapes** (hearts, snowflakes, etc.):
- Use combinations of polygons and ellipses
- Calculate points carefully for symmetry
- Add details (a heart can have a highlight curve, snowflakes have intricate branches)

Be creative and detailed! A good GIF should look polished, not like placeholder graphics.

## Utility Concepts (implement in the build script)

The original skill shipped these as Python modules. In Muse, implement the same ideas inside the small build script you write for each GIF:

### Frame Builder
Assembles frames and optimizes on save:
- Collect PIL Image frames in order
- On save: quantize all frames to one shared palette at the target color count, remove consecutive duplicate frames, and write with the frame duration derived from fps

### Validators
Check the finished GIF against its destination before delivering:
- Open the saved file and confirm dimensions, frame count, duration, and file size
- For a Slack emoji target: 128x128 and under 3 seconds; for other targets, confirm the size is reasonable for the slot the user named
- If validation fails, adjust colors, fps, or dimensions and rebuild rather than delivering an oversized file

### Easing Functions
Smooth motion instead of linear. Implement an interpolate helper:

```python
def interpolate(start, end, t, easing='ease_out'):
    # t is progress from 0.0 to 1.0; apply the easing curve, then lerp
    ...
```

Available curves: linear, ease_in, ease_out, ease_in_out, bounce_out, elastic_out, back_out. The standard formulas for these curves are short and well known; write them directly.

### Frame Helpers
Convenience functions worth writing once per script:
- Blank frame in a solid color
- Vertical gradient background (lerp between two colors per row)
- Circle, star, and simple text drawing helpers built on ImageDraw

## Animation Concepts

### Shake/Vibrate
Offset object position with oscillation:
- Use `math.sin()` or `math.cos()` with frame index
- Add small random variations for natural feel
- Apply to x and/or y position

### Pulse/Heartbeat
Scale object size rhythmically:
- Use `math.sin(t * frequency * 2 * math.pi)` for smooth pulse
- For heartbeat: two quick pulses then pause (adjust sine wave)
- Scale between 0.8 and 1.2 of base size

### Bounce
Object falls and bounces:
- Use `interpolate()` with `easing='bounce_out'` for landing
- Use `easing='ease_in'` for falling (accelerating)
- Apply gravity by increasing y velocity each frame

### Spin/Rotate
Rotate object around center:
- PIL: `image.rotate(angle, resample=Image.BICUBIC)`
- For wobble: use sine wave for angle instead of linear

### Fade In/Out
Gradually appear or disappear:
- Create RGBA image, adjust alpha channel
- Or use `Image.blend(image1, image2, alpha)`
- Fade in: alpha from 0 to 1
- Fade out: alpha from 1 to 0

### Slide
Move object from off-screen to position:
- Start position: outside frame bounds
- End position: target location
- Use `interpolate()` with `easing='ease_out'` for smooth stop
- For overshoot: use `easing='back_out'`

### Zoom
Scale and position for zoom effect:
- Zoom in: scale from 0.1 to 2.0, crop center
- Zoom out: scale from 2.0 to 1.0
- Can add motion blur for drama (PIL filter)

### Explode/Particle Burst
Create particles radiating outward:
- Generate particles with random angles and velocities
- Update each particle: `x += vx`, `y += vy`
- Add gravity: `vy += gravity_constant`
- Fade out particles over time (reduce alpha)

## Optimization Strategies

Only when asked to make the file size smaller, implement a few of the following methods:

1. **Fewer frames** - Lower FPS (10 instead of 20) or shorter duration
2. **Fewer colors** - Quantize to 48 colors instead of 128
3. **Smaller dimensions** - 128x128 instead of 480x480
4. **Remove duplicates** - Drop consecutive identical frames before saving
5. **Emoji mode** - Combine all of the above for the smallest result: 128x128, 48 colors, duplicates removed, short duration

## Philosophy

This skill provides:
- **Knowledge**: Destination requirements and animation concepts
- **Approach**: The builder, validator, easing, and frame helper patterns to implement per GIF
- **Flexibility**: Create the animation logic using PIL primitives

It does NOT provide:
- Rigid animation templates or pre-made functions
- Emoji font rendering (unreliable across platforms)
- A library of pre-packaged graphics built into the skill

**Note on user uploads**: This skill doesn't include pre-built graphics, but if a user uploads an image, use PIL to load and work with it - interpret based on their request whether they want it used directly or just as inspiration.

Be creative! Combine concepts (bouncing + rotating, pulsing + sliding, etc.) and use PIL's full capabilities.

## Dependencies

The build script needs these Python packages in whatever shell environment runs it:

```bash
pip install pillow imageio numpy
```
