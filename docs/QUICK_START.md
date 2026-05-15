# 🚀 Quick Start Guide - Kabaddi Arena

## ⚡ 3-Step Setup

### 1️⃣ Fix Java Path (Important!)
```bash
# Current (Wrong): C:\JAVA\jdk-1.8\bin
# Should be: C:\JAVA\jdk-1.8

# Or install Java 11+
```

**How to fix:**
1. Press `Win + R`
2. Type `sysdm.cpl` and press Enter
3. Go to **Advanced** tab → **Environment Variables**
4. Find `JAVA_HOME` → Edit → Remove `\bin` from path
5. Click OK

### 2️⃣ Open in Android Studio
1. Open Android Studio
2. File → Open → Select `KabaddiArena` folder
3. Wait for Gradle sync (may take 2-3 minutes)
4. If prompted, click "Trust Project"

### 3️⃣ Run on Emulator
1. Click **Device Manager** (phone icon on right sidebar)
2. Select **Pixel 7** or **Pixel 8** emulator
3. Click green **Run** button (▶️)
4. Wait for app to install and launch

---

## 🎯 App Flow

```
Match History (Home)
    ↓
New Match (Bottom Nav)
    ↓
Match Setup (Enter player name, opponent, date)
    ↓
Live Logger (Tap raid/tackle buttons)
    ↓
Performance Card (View stats, share image)
    ↓
Heatmap (Visual field analysis)
```

---

## 🧪 Test Scenario

1. **Create a match**:
   - Player: "Rahul Patil"
   - Opponent: "U Mumba"
   - Date: Today

2. **Log events**:
   - Tap "RAID ✓" 5 times
   - Tap "RAID ✗" 2 times
   - Tap "TACKLE ✓" 3 times
   - Tap "TOUCH POINT" 2 times

3. **End match** → View performance card
4. **Check stats**:
   - Raid Success: 71% (5/7)
   - Total Points: 10

5. **View heatmap** → See event markers

---

## 🐛 Common Issues

### Issue: "JAVA_HOME is invalid"
**Fix**: Remove `\bin` from JAVA_HOME path (see Step 1)

### Issue: "Cannot resolve symbol R"
**Fix**: Build → Clean Project → Rebuild Project

### Issue: "Navigation class not found"
**Fix**: Build → Rebuild Project (generates SafeArgs classes)

### Issue: Gradle sync fails
**Fix**: File → Invalidate Caches → Restart

---

## 📱 Emulator Requirements

- **API Level**: 24 or higher (Android 7.0+)
- **Recommended**: Pixel 7 or Pixel 8
- **RAM**: 2GB minimum

---

## ✅ Success Checklist

- [ ] Java path fixed
- [ ] Gradle sync completed
- [ ] Build successful (no errors)
- [ ] Emulator running
- [ ] App installed and launched
- [ ] Can create a match
- [ ] Can log events
- [ ] Can view performance card
- [ ] Can see heatmap

---

## 🎓 For Viva Demo

**Show these features:**
1. ✅ Match setup with date picker
2. ✅ Live logger with real-time stats
3. ✅ Undo functionality
4. ✅ Performance card with calculations
5. ✅ Heatmap visualization
6. ✅ Match history list

**Explain:**
- MVVM architecture
- Room DB for offline storage
- LiveData for reactive UI
- Coroutines for async operations

---

**Need help? Check PROJECT_SETUP_COMPLETE.md for detailed documentation!**
