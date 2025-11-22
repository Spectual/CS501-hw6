# CS501-hw6

## Q1 Altimeter (Pressure-Based Altitude)

```
./Altimeter
```

## Q2 Compass & Digital Level

```
./CompassLevel
```

## Q3 Sound Meter (Decibel Detector)

```
./SoundMeter
```

## Q4 Gyroscope Ball Maze

```
./BallMaze
```

## Q5 Location Info + Google Maps

```
./LocationInfo
```

## Q6 Polyline & Polygon (Google Maps)

```
./PolyTrail
```
## **How to Use the Apps**

1. Clone this repository:

```
git clone https://github.com/Spectual/CS501-hw6.git
```

1. Open the root folder in **Android Studio**.
2. Open the **root folder** in Android Studio.
3. Each subfolder is a standalone Android Studio project.
4. To run an app:
   - Open the specific folder directly in Android Studio, or
   - Use **File > Open...** and select the module you want.
   - Press ▶ Run to launch the app on an emulator or a real device.

---

# **Explanation of the Apps**

---

# **1. Altimeter (Q1)**

- **Task:** Use the **pressure sensor** to calculate altitude with the barometric formula.
- **Features:**  
  - Uses `TYPE_PRESSURE` + given altitude equation  
  - Canvas UI that darkens with altitude  
  - Slider to simulate pressure changes for testing  
- **State:** Live altitude displayed and updated via `mutableStateOf`.

### **AI Usage**
- **How I used AI:**  
  Used ChatGPT to scaffold pressure-sensor code and altitude formula, plus simple Compose UI structure.
- **Where AI misunderstood:**  
  Initially suggested using fused-location altitude; corrected back to **strictly pressure-based altitude** per assignment.

---

# **2. Compass & Digital Level (Q2)**

- **Task:** Create a **magnetometer + accelerometer** compass and **gyroscope-based digital level**.
- **Features:**  
  - Uses `getRotationMatrix()` → azimuth heading  
  - Canvas-drawn compass needle  
  - Gyroscope-based roll/pitch with real-time updates  

### **AI Usage**
- **How I used AI:**  
  Asked for vector math explanation and compose-based Canvas rotation examples.
- **Where AI misunderstood:**  
  Initially used deprecated orientation APIs; corrected to the modern accelerometer + magnetometer method.

---

# **3. Sound Meter (Q3)**

- **Task:** Use microphone + AudioRecord to compute **decibel (dB)** values.
- **Features:**
  - Raw PCM read via `AudioRecord`  
  - RMS → dB conversion  
  - Dynamic sound meter bar (green/red)  
  - Alerts user when noise exceeds threshold  

### **AI Usage**
- **How I used AI:**  
  Used ChatGPT to verify RMS → dB formula and AudioRecord buffer setup.
- **Where AI misunderstood:**  
  First version suggested MediaRecorder (not allowed); replaced with the correct `AudioRecord`.

---

# **4. Ball Maze Game (Q4)**

- **Task:** Use **gyroscope tilt** to move a ball inside a maze.
- **Features:**
  - 2D Canvas maze with walls  
  - Gyroscope rotation → velocity  
  - Collision detection

### **AI Usage**
- **How I used AI:**  
  Requested help with simplifying collision logic and converting gyro rotation to world movement.
- **Where AI misunderstood:**  
  Initial answer used accelerometer instead of gyroscope; corrected to use `TYPE_GYROSCOPE` per instructions.

---

# **5. Location Info & Map Markers (Q5)**

- **Task:** Use Google Maps to show user location + marker + address.
- **Features:**
  - Location permission flow  
  - Google Map centered on user location  
  - Reverse geocoding to display address  
  - User can tap map to place custom markers 

### **AI Usage**
- **How I used AI:**  
  Asked ChatGPT for Maps Compose API structure and reverse-geocoding examples.
- **Where AI misunderstood:**  
  Early responses suggested deprecated Maps V1 Fragment; switched to **Maps Compose 2.x**.

---

# **6. Polyline & Polygon on Maps (Q6)**

- **Task:** Draw a hiking-trail polyline + polygon area (park), both customizable.
- **Features:**
  - Polyline representing trail
  - Polygon highlighting a park
  - Click listeners show info about trail or area  
  - Simple UI buttons for color + sliders for width  
  - Fully based on Maps Compose overlays

### **AI Usage**
- **How I used AI:**  
  Requested a scaffold for polyline/polygon overlays and customization UI (sliders, color chips).
- **Where AI misunderstood:**  
  First attempt used MapFragment with XML—corrected to all-Compose implementation to match project style.

---