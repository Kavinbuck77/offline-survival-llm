# Survival Assistant - Mobile Integration Ready

## Quick Start

### 1. Build the Project

```cmd
build.cmd
```

### 2. Test Locally

```cmd
# Interactive mode
java -cp "bin;lib\json.jar" Main

# Test with input
powershell -NoProfile -Command "'how do I purify water?' | java -cp 'bin;lib\\json.jar' Main"
```

### 3. Run API Server for Mobile

```cmd
java -cp "bin;lib\json.jar" SurvivalAPI
```

## Mobile App Integration

### Option 1: Backend API (Recommended)

- Run the Java API server on your computer/server
- Mobile app connects via HTTP to `http://YOUR_IP:8080/query?text=YOUR_QUESTION`
- Example Flutter code provided in `mobile_app_example.dart`

### Option 2: On-Device Models (Advanced)

- Use mobile-compatible LLMs like those from Google ML Kit
- Convert knowledge base to mobile format
- Requires significant development work

## Test Cases

### Emergency Situations

```
I am bleeding heavily from a cut
I think I have a broken leg
I'm having trouble breathing
I was stung by a snake
```

### Medical Symptoms

```
I have a headache, nausea, and I'm shivering
My skin is burning and I feel weak
I have stomach cramps and diarrhea
```

### Environment & Navigation

```
It's cold and snowy, what should I do?
I am completely lost, which way should I go?
How do I find north without a compass?
```

### Crafting & Inventory

```
add knife
add rope
show inventory
what can i craft
how do I make a fishing spear
```

### Planning & Memory

```
I am cold and wet, what next?
then what should I do?
what did I say earlier?
remember
```

## API Usage

### Start Server

```cmd
java -cp "bin;lib\json.jar" SurvivalAPI
```

### Query Format

```
GET http://localhost:8080/query?text=how+do+I+purify+water
```

### Response

```
HTTP/1.1 200 OK
Content-Type: text/plain

=== WATER PURIFICATION ===
- Boiling water for 5 minutes kills bacteria, viruses, and parasites.
- If water is cloudy, filter through cloth first.
- Always bring to rolling boil.
```

## Files Overview

- `src/Main.java` - Core survival logic
- `src/SurvivalAPI.java` - HTTP API wrapper for mobile
- `data/survival.json` - Knowledge base
- `comprehensive_test_inputs.txt` - All test cases
- `run_tests.cmd` - Automated testing
- `mobile_app_example.dart` - Flutter mobile app template

## Features

✅ **Offline Operation** - No internet required
✅ **Emergency Detection** - Automatic critical situation handling
✅ **Medical Assessment** - Symptom analysis and treatment
✅ **Environmental Awareness** - Risk evaluation and adaptation
✅ **Navigation Guidance** - Direction finding and signaling
✅ **Crafting Instructions** - Tool and shelter building
✅ **Inventory Management** - Resource tracking
✅ **Memory System** - Conversation context retention
✅ **Mobile API** - HTTP interface for apps

## Mobile Development Notes

1. **Network Security**: Add proper CORS headers for production
2. **Error Handling**: Implement retry logic in mobile app
3. **Offline Fallback**: Cache responses for offline use
4. **UI/UX**: Add loading states and error messages
5. **Testing**: Test on actual devices, not just emulator

## Troubleshooting

- **Compilation Issues**: Run `build.cmd` to compile all files
- **Port Conflicts**: Change PORT in SurvivalAPI.java if 8080 is busy
- **Network Issues**: Ensure firewall allows port 8080
- **Mobile Connection**: Use your computer's IP address, not localhost
