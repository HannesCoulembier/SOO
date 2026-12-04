import base64
import json
import cv2

cap = cv2.VideoCapture("badapple.mov")
frames_64url = []

# Target low resolution (e.g., 64x48 or 128x96) to keep the JSON file lightweight
width, height = 400, 300

while True:
    ret, frame = cap.read()
    if not ret:
        break

    # Convert to grayscale and resize
    gray = cv2.cvtColor(frame, cv2.COLOR_BGR2GRAY)
    small = cv2.resize(gray, (width, height), interpolation=cv2.INTER_AREA)

    # Encode as PNG or JPEG (JPEG is smaller; PNG is crisper for pure black/white)
    _, buffer = cv2.imencode(".png", small)
    b64_str = base64.b64encode(buffer).decode("utf-8")

    # Format as a valid data URL
    frames_64url.append(f"data:image/png;base64,{b64_str}")

cap.release()

with open("bad_apple_frames.json", "w") as f:
    json.dump(frames_64url, f)

print(f"Exported {len(frames_64url)} frames.")
