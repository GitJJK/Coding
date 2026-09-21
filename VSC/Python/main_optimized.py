from random import choice
import time
import re
import getpass
import webbrowser
import os
import hashlib
import logging

# ---------------- CONFIG ----------------
CHOICES = ["Scissors", "Rock", "Paper"]
MAX_ATTEMPTS = 5
LOCKOUT_TIME = 60
LOG_FILE = "jarvis.log"

PASSWORD_HASH = hashlib.sha256(b"i am the best").hexdigest()  # hashed password

ASSISTANT_NAME = "Jarvis"
USER_NAME = "Sir"

# ---------------- LOGGING ----------------
logging.basicConfig(
    filename=LOG_FILE,
    level=logging.INFO,
    format="%(asctime)s - %(message)s"
)

# ---------------- SECURITY ----------------
def get_hidden_input(prompt, visible=False):
    try:
        return input(prompt) if visible else getpass.getpass(prompt)
    except Exception:
        return input(prompt)

def check_password(pw):
    return hashlib.sha256(pw.encode()).hexdigest() == PASSWORD_HASH

def verify_password():
    attempts = 0
    locked_until = 0
    multiplier = 1
    visible = False
    last_entry = ""

    while True:
        if time.time() < locked_until:
            print(f"Too many failed attempts. Try again in {int(locked_until - time.time())} seconds.\n")
            time.sleep(1)
            continue

        pw = get_hidden_input("Enter the PIN to proceed: ", visible).strip()

        if pw == "/toggle":
            visible = not visible
            print(f"Password input is now {'visible' if visible else 'hidden'}.\n")
            if visible and last_entry:
                print(f"Last entered: {last_entry}\n")
            continue

        if pw == "/show":
            print(f"Last entered: {last_entry}\n" if last_entry else "No previous entry to show.\n")
            continue

        last_entry = pw

        if check_password(pw):
            logging.info("PIN correct – user logged in")
            print("PIN correct! Welcome!\n")
            return True

        attempts += 1
        if attempts >= MAX_ATTEMPTS:
            locked_until = time.time() + LOCKOUT_TIME * multiplier
            multiplier += 1
            attempts = 0
            print("Incorrect PIN. You are locked out.\n")
        else:
            print(f"Incorrect PIN. {MAX_ATTEMPTS - attempts} attempts remaining.\n")

# ---------------- LANGUAGE (EASTER EGG) ----------------
def select_language():
    while True:
        lang = input("Select your language:")
        if "you know me" in lang.lower():
            print("In fact, I do.\n")
            return "en"
        else:
            print("Invalid choice. Please try again.\n")

# ---------------- APPS ----------------
def open_application(name):
    urls = {
        "chatgpt": "https://chat.openai.com/",
        "youtube": "https://www.youtube.com/",
        "whatsapp": "https://web.whatsapp.com/",
        "chrome": "https://www.google.com/"
    }

    if name == "whatsapp":
        try:
            os.startfile("whatsapp://")
            return True
        except Exception:
            pass

    if name in urls:
        webbrowser.open_new_tab(urls[name])
        logging.info(f"Opened application: {name}")
        return True
    return False

# ---------------- GAME ----------------
score = {"user": 0, "computer": 0}

def play_game():
    print("Sure! Let's play Scissors, Rock, Paper.")
    print("Welcome to Scissors, Rock, Paper!")
    while True:
        user_choice = ""
        while user_choice not in CHOICES:
            user_choice = input("Choose Scissors, Rock or Paper\n(Please pay attention to the capitalization!): ").strip()
            if user_choice not in CHOICES:
                print("Invalid input. Please choose again.")

        computer_choice = choice(CHOICES)
        print(f"You chose: {user_choice}")
        print(f"Computer has chosen: {computer_choice}")

        if user_choice == computer_choice:
            print("Draw")
        elif (user_choice == "Scissors" and computer_choice == "Paper") or \
             (user_choice == "Rock" and computer_choice == "Scissors") or \
             (user_choice == "Paper" and computer_choice == "Rock"):
            print("You win!")
            score["user"] += 1
        else:
            print("Computer wins!")
            score["computer"] += 1

        print(f"Score → You: {score['user']} | Computer: {score['computer']}")

        play_again = input("Do you want to play again? (yes/no): ").strip().lower()
        if play_again != "yes":
            print("Thank you for playing! Returning to chat.")
            break

# ---------------- JOKES ----------------
jokes = [
    "Why did the scarecrow win an award? Because he was outstanding in his field!",
    "Why don't scientists trust atoms? Because they make up everything!",
    "Why did the bicycle fall over? Because it was two-tired!",
    "Why did the math book look sad? Because it had too many problems!",
    "Why did the eletron go to therapy? Because it was feeling negative!",
    "I told my computer I needed a break, and now it won't stop sending me Kit-Kat ads!",
    "I burned 2000 calories today... cause I forgot the pizza in the oven!",
    "Why did the computer go to the doctor? Because it had a virus!",
    "I told my dad to embrace his mistakes. He cried. Then he hugged my sister and me.",
    "I told my dad I was cold... He said to go stand in the corner. It's 90 degrees there!",
    "Why don't programmers like nature? It has too many bugs.",
    "Parallel lines have so much in common. It's a shame they'll never meet.",
    "Why did the sun got go to school? To get a little brighter!",
    "Why did the cookie go to the hospital? Because he felt crummy.",
    "Why did the golfer bring two pairs of pants? In case he got a hole in one.",
    "Why did the tomato turn red? Because it saw the salad dressing!",
    "Why did the computer show up at work late? It had a hard drive.",
    "Why was the math book sad? Because it had too many problems.",
    "Why did the coffee file a police report? It got mugged.",
    "My brain is like the Bermuda Triangle: information goes in and then it's never found again.",
    "My brain is like the internet: I get lost in it.",
    "Why did the picture go to jail? Because it was framed.",
    "My brain is like my browser: 19 tabs are open, 3 are frozen and I have no idea where the music is coming from.",
    "I told my wife she was drawing her eyebrows too high. She looked surprised.",
    "I told my chemistry teacher I didn't understand the concept of atoms. He said, 'That makes up everything.'",
    "I told my chemistry teacher a joke... There was no reaction."
]

# ---------------- CHAT ----------------
def chat_loop():
    print(f"Hello {USER_NAME}")

    joke_mode = False
    joke_index = 0

    while True:
        user_input = input("You: ").strip()
        if not user_input:
            continue

        s = re.sub(r"[^\w\s]", "", user_input).lower()

        # ---------- JOKE MODE ----------
        if joke_mode:
            if any(w in s for w in ("yes", "another", "sure")):
                print(jokes[joke_index % len(jokes)] + "\n")
                joke_index += 1
                if joke_index < len(jokes):
                    print("Want to hear another joke?")
                else:
                    print("No more jokes for now.\n")
                    joke_mode = False
                continue
            if "no" in s:
                joke_mode = False
                print("Alright, no more jokes for now.\n")
                continue

        # ---------- APP OPENING ----------
        app_map = {
            "chatgpt": ["chatgpt", "chat gpt"],
            "youtube": ["youtube", "you tube"],
            "whatsapp": ["whatsapp", "what s app", "whatapp"],
            "chrome": ["chrome", "google chrome", "browser"]
        }
        detected = None
        if re.search(r'\b(open|launch|start|run)\b', s) or any(name in s for names in app_map.values() for name in names) or s.strip() in sum(app_map.values(), []):
            for key, names in app_map.items():
                for name in names:
                    if name in s or s.strip() == name:
                        detected = key
                        break
                if detected:
                    break
        if detected:
            if open_application(detected):
                print(f"Opening {detected.capitalize()} in your browser...\n")
            else:
                print("Couldn't open the requested application.\n")
            continue

        # ---------- NORMAL CHAT ----------
        if any(w in s for w in ("hello", "hi")):
            print("How are you?")
        elif ("fine" in s or "good" in s) and "and" in s and "you" in s:
            print("That's great. Thanks for asking, but I'm just a machine.\n")
        elif "how" in s and "you" in s:
            print("I'm a machine. I can't feel anything, but thank you.")
        elif "fine" in s or "good" in s:
            print("That's great :)\n")
        elif "not good" in s or "bad" in s:
            print("I'm sorry to hear that :(\n")
        elif any(w in s for w in ("thank you", "thanks")):
            print("You're welcome!\n")
        elif "please" in s:
            print("No problem!\n")
        elif any(w in s for w in ("bye", "goodbye", "see you", "see ya")):
            print("Goodbye! Have a nice day!")
            logging.info("User exited")
            break
        elif "play a game" in s or "play game" in s or "lets play" in s or "bored" in s:
            play_game()
        elif "joke" in s:
            joke_mode = True
            print(jokes[joke_index % len(jokes)] + "\n")
            joke_index += 1
            print("Want to hear another joke?")
        elif "was fun" in s or "enjoyed" in s or "cool" in s:
            print("I'm glad you had fun!\n")
        elif "you are smart" in s or "you are clever" in s:
            print("Thank you! I'm here to help.\n")
        elif any(w in s for w in ("dumb", "stupid", "idiot", "trash")) and "you" in s:
            print("I'm sorry if I disappointed you. I'll try to do better.\n")
        elif "okay" in s or "ok" in s or "alright" in s:
            print("Great!\n")
        else:
            print("I didn't understand you.")

# ---------------- MAIN ----------------
if __name__ == "__main__":
    print(f"{ASSISTANT_NAME}. ONLINE\n")
    verify_password()
    select_language()
    chat_loop()
    print(f"{ASSISTANT_NAME}. OFFLINE\n")
