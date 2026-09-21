// =================================================================
//  2FA DOOR LOCK  –  Arduino UNO
//  Components: 4×4 Keypad | MFRC522 RFID | 16×2 LCD (I2C) | Servo 
//  
//  Required Libraries (install via Library Manager):
//    • Keypad                by Mark Stanley 
//    • MFRC522               by GithubCommunity 
//    • LiquidCrystal_I2C     by Frank de Brabander 
//    • Servo                 (built-in) 
// ============================================================
#include <Keypad.h>
#include <MFRC522.h>
#include <LiquidCrystal_I2C.h>
#include <Servo.h>
#include <SPI.h>
// ── PIN DEFINITIONS ─────────────────────────────────────────
#define SERVO_PIN    3
#define RFID_SS_PIN  10
#define RFID_RST_PIN 9
// ── KEYPAD LAYOUT (4×4) ─────────────────────────────────────
const byte ROWS = 4, COLS = 4;
char keys[ROWS][COLS] = {
  {'1','2','3','A'},
  {'4','5','6','B'},
  {'7','8','9','C'},
  {'*','0','#','D'}
};
//  A  = toggle code visibility
//  *  = backspace / cancel
//  #  = confirm / submit code
byte rowPins[ROWS] = {A0, A1, A2, A3};
byte colPins[COLS] = {4,  5,  6,  7 };
Keypad keypad = Keypad(makeKeymap(keys), rowPins, colPins, ROWS, COLS);
// ── LCD  (I2C address 0x27, 16 columns, 2 rows) ─────────────
LiquidCrystal_I2C lcd(0x27, 16, 2);
// ── RFID ────────────────────────────────────────────────────
MFRC522 rfid(RFID_SS_PIN, RFID_RST_PIN);
// ── SERVO ───────────────────────────────────────────────────
Servo lockServo;
const int ANGLE_LOCKED   = 0;
const int ANGLE_UNLOCKED = 90;
// ── CONFIGURATION ───────────────────────────────────────────
// Change these to values:
const String SECRET_CODE = "658293";              //secret code
// RFID tag UID  →  scan once and read it from Serial Monitor,
// then replace the bytes below.
const byte AUTH_UID[]  = {0x33, 0x88, 0x3C, 0x2D};
const byte AUTH_UID_LEN = 4;
// How long (ms) the lock stays open before auto-locking
const unsigned long UNLOCK_DURATION = 7000;
// ── STATE MACHINE ───────────────────────────────────────────
enum State { LOCKED, RFID_WAIT, UNLOCKED, ERR };
State state = LOCKED;
// ── GLOBALS ─────────────────────────────────────────────────
String entered  = "";
bool   showCode = false;
unsigned long unlockTime = 0;
// ════════════════════════════════════════════════════════════
void setup() {
  Serial.begin(9600);
  SPI.begin();
  rfid.PCD_Init();
  lcd.init();
  lcd.backlight();
  lockServo.attach(SERVO_PIN);
  lockServo.write(ANGLE_LOCKED);
  showLockedScreen();
  Serial.println("System ready. Scan a tag to print its UID.");
}
// ════════════════════════════════════════════════════════════
void loop() {
  char key = keypad.getKey();
  switch (state) {
    case LOCKED:    handleLocked(key);    break;
    case RFID_WAIT: handleRFIDWait(key);  break;
    case UNLOCKED:  handleUnlocked(key);  break;
    case ERR:       handleError(key);     break;
  }
}
// ── LOCKED ──────────────────────────────────────────────────
void handleLocked(char key) {
  if (!key) return;
  if (key == 'A') {                       // toggle visibility
    showCode = !showCode;
    updateCodeDisplay();
  } else if (key == '*') {               // backspace
    if (entered.length() > 0) {
      entered.remove(entered.length() - 1);
      updateCodeDisplay();
    }
  } else if (key == '#') {               // submit
    checkCode();
  } else if (isDigit(key) && entered.length() < 6) {
    entered += key;
    updateCodeDisplay();
  }
}
// ── RFID WAIT ───────────────────────────────────────────────
void handleRFIDWait(char key) {
  if (key == '*') {                      // cancel → back to LOCKED
    entered = "";
    state   = LOCKED;
    showLockedScreen();
    return;
  }
  if (!rfid.PICC_IsNewCardPresent() || !rfid.PICC_ReadCardSerial()) return;
  // Print UID to Serial Monitor (useful for setup)
  Serial.print("Card UID:");
  for (byte i = 0; i < rfid.uid.size; i++) {
    if (rfid.uid.uidByte[i] < 0x10) Serial.print("0"); // führende Null
    Serial.print(rfid.uid.uidByte[i], HEX);
    Serial.print(" ");
  }
  Serial.println();
  if (checkRFID()) {
    unlock();
  } else {
    showErr("Wrong RFID Tag!");
  }
  rfid.PICC_HaltA();
  rfid.PCD_StopCrypto1();
}
// ── UNLOCKED ────────────────────────────────────────────────
void handleUnlocked(char key) {
  // Auto-lock after UNLOCK_DURATION
  if (millis() - unlockTime >= UNLOCK_DURATION) { lock(); return; }
  // Manual lock
  if (key == '*') lock();
}
// ── ERROR ───────────────────────────────────────────────────
void handleError(char key) {
  if (key) {                             // any key → reset
    entered = "";
    state   = LOCKED;
    showLockedScreen();
  }
}
// ── HELPERS ─────────────────────────────────────────────────
void checkCode() {
  lcd.clear();
  if (entered == SECRET_CODE) {
    lcd.setCursor(0, 0); lcd.print("Code: CORRECT! ");
    lcd.setCursor(0, 1); lcd.print("Scan RFID now..");
    entered = "";
    state   = RFID_WAIT;
  } else {
    showErr("Wrong Code!");
    entered = "";
  }
}
bool checkRFID() {
  if (rfid.uid.size != AUTH_UID_LEN) return false;
  for (byte i = 0; i < AUTH_UID_LEN; i++)
    if (rfid.uid.uidByte[i] != AUTH_UID[i]) return false;
  return true;
}
void unlock() {
  state      = UNLOCKED;
  unlockTime = millis();
  lockServo.write(ANGLE_UNLOCKED);
  lcd.clear();
  lcd.setCursor(0, 0); lcd.print("Status: UNLOCKED");
  lcd.setCursor(0, 1); lcd.print("* to lock early ");
}
void lock() {
  lockServo.write(ANGLE_LOCKED);
  entered  = "";
  showCode = false;
  state    = LOCKED;
  showLockedScreen();
}
void showLockedScreen() {
  lcd.clear();
  lcd.setCursor(0, 0); lcd.print("Status: LOCKED  ");
  lcd.setCursor(0, 1); lcd.print("Code:           ");
}
void updateCodeDisplay() {
  lcd.setCursor(0, 0); lcd.print("Status: LOCKED  ");
  lcd.setCursor(6, 1);
  String disp = "";
  for (size_t i = 0; i < entered.length(); i++)
    disp += (showCode ? entered[i] : '*');
  while (disp.length() < 6) disp += '_';
  lcd.print(disp + "  ");
}
void showErr(String msg) {
  state = ERR;
  lcd.clear();
  lcd.setCursor(0, 0); lcd.print("!! ERROR !!     ");
  lcd.setCursor(0, 1); lcd.print(msg.substring(0, 16));
}