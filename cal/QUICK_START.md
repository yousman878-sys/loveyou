# ⚡ Quick Start Guide - PlannerPro Calendar

## What's New? 🎯

### 1️⃣ **Description Field** (Hidden from cells, visible in tooltips)
- Create event → Fill form → Scroll to bottom → See "📝 DESCRIPTION" field
- Type your description → Save → Hover over event → See description in tooltip

### 2️⃣ **Smart Hour Input** (Multiple formats accepted)
- Enter "9" → becomes "09:00"
- Enter "9h30" → becomes "09:30"  
- Enter "0930" → becomes "09:30"
- Enter "09:30" → stays "09:30"

### 3️⃣ **Click to Add Events** (Pre-fills date/time)
- **Weekly view**: Click empty cell → Form opens with day & hour pre-filled
- **Monthly view**: Click empty day → Form opens with date pre-filled

### 4️⃣ **Clean Display** (Description not cluttering cells)
- Calendar shows: "HH:mm - Event Title"
- Hover to see: Full details including description

---

## How to Use 📖

### Create Event with Description
```
1. Click "➕ AJOUTER ÉVÉNEMENT"
2. Fill in: Title, Date, Hour, Responsible
3. Add participants (optional)
4. Scroll down → Type in "📝 DESCRIPTION" field
5. Click "➕ Ajouter"
```

### Use Different Hour Formats
```
Preferred entries:
- "09:30" (most formal)
- "9h30" (French style)
- "0930" (military style)
- "9" (just the hour)

All convert to "HH:mm" internally (for reminders)
```

### Quick Add from Calendar
```
Weekly View (PLANNING 7J):
1. Click empty cell in the grid
2. Dialog: "Voulez-vous ajouter un événement ?"
3. Form opens → date & hour already filled
4. Just add title, responsible, description
5. Save

Monthly View (CALENDRIER):
1. Click empty area in a day
2. Dialog: "Voulez-vous ajouter un événement ?"
3. Form opens → date already filled
4. Select hour and fill other fields
5. Save
```

### See Description
```
1. Create event with description
2. Go to calendar view
3. Cell shows: "14:30 - Team Meeting" (no description)
4. Hover over the cell
5. Tooltip appears: Shows description and other details
```

---

## Files Changed 📝

### ✅ AgendaForm.java (NEW & IMPROVED)
- Added description field
- Accepts multiple hour formats
- Pre-fills form when clicking cells
- Window enlarged to fit everything

### ✅ HebdoPanelNew.java (FIXED)
- No more scrollbar overlap
- Better grid layout
- Cells properly sized

### ✅ MensuelPanel.java (IMPROVED)
- Description hidden from cells
- Description visible on hover
- Cleaner display

### ✅ Others (NO CHANGES NEEDED)
- Agenda.java - Already has description field
- AgendaView.java - Already has reminders & shortcuts
- AgendaController.java - Already has CRUD operations

---

## Build & Run 🚀

### Compile
```bash
cd "C:\Users\yousm\OneDrive\Desktop\cal"
mvn clean package -DskipTests
```

### Run
```bash
mvn exec:java -Dexec.mainClass="com.agenda.Main"
```

### Or Run JAR
```bash
java -jar target/agenda-1.0-SNAPSHOT.jar
```

---

## Quick Test ✅

```
1. Click "➕ AJOUTER ÉVÉNEMENT"
   → Check: "📝 DESCRIPTION" field visible below Participants

2. Try hour input "9h30"
   → Check: System accepts it and converts to "09:30"

3. Go to weekly view → Click empty cell
   → Check: Form opens with date & hour pre-filled

4. Create event with description "Test description"
   → Check: Cell shows "14:30 - Meeting" (no description)
   → Hover: Tooltip shows description

5. Reminders should trigger within 60 minutes of event time
```

---

## Features Overview 🎨

| Feature | Before | After | User Benefit |
|---------|--------|-------|--------------|
| Description | Model only | Form field visible | Can add details during event creation |
| Hour input | Dropdown only | Multiple formats | Faster, more flexible input |
| Cell click | Nothing | Quick add dialog | Create events faster |
| Cell display | Clean | Cleaner | More organized calendar |
| Tooltip | Basic | Rich details | See description without clutter |

---

## Keyboard Shortcuts ⌨️

| Key | Action |
|-----|--------|
| Ctrl+N | New event |
| Delete | Remove selected event |
| (Mouse hover) | Show description in tooltip |

---

## Common Questions ❓

### Q: Where is the description field?
**A**: Scroll down in the event form, below the Participants section

### Q: Why can't I see description in the calendar?
**A**: By design - calendar cells show only "HH:mm - Title" to keep them clean. Hover to see description in tooltip.

### Q: What hour formats are accepted?
**A**: "09:30", "9:30", "9h30", "0930", "9" - all work!

### Q: How do I quickly add events?
**A**: Click on any empty cell in the weekly or monthly view, then fill the pre-filled form

### Q: Do reminders work with different hour formats?
**A**: Yes! All formats are normalized to "HH:mm" before storage, so reminders work correctly

---

## Troubleshooting 🔧

| Issue | Solution |
|-------|----------|
| Description field not visible | Resize window or maximize it |
| Hour format rejected | Use formats like "09:30", "9h30", "0930", or "9" |
| Click on cell not working | Make sure cell is empty (no existing events) |
| Can't see description | Hover over event cell to see tooltip |
| Reminders not working | Check hour is within 60 min of current time |

---

## Next Steps 📋

1. **Compile** the project: `mvn clean package`
2. **Run** the application
3. **Test** each feature using the examples above
4. **Report** any issues

---

## Need Help? 🆘

See detailed documentation:
- **TESTING_GUIDE.md** - Comprehensive test cases
- **CHANGES_SUMMARY.md** - What changed and why
- **CODE_CHANGES_REFERENCE.md** - Detailed code changes

---

**Version**: 1.0  
**Status**: Ready for Testing  
**Last Updated**: 2025

---

## 🎉 Enjoy Your Enhanced Calendar!

All requested features are now implemented and ready to use!
