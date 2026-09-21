from random import choice
import time
import re
import getpass
import webbrowser
import os
import subprocess
import shutil
import urllib.parse
import pyttsx3  # Neu: Für die Sprachausgabe

# --- Sprach-Engine Setup ---
engine = pyttsx3.init()
engine.setProperty("rate", 180)  # Geschwindigkeit (Standard ist ca. 200)
engine.setProperty("volume", 1.0)  # Lautstärke (0.0 bis 1.0)


def speak(text):
    """Gibt Text in der Konsole aus und spricht ihn laut."""
    print(f"J.A.R.V.I.S.: {text}")
    engine.say(text)
    engine.runAndWait()


CHOICES = ["Scissors", "Rock", "Paper"]
PASSWORD = "i am the best"
MAX_ATTEMPTS = 5
LOCKOUT_TIME = 60


def get_hidden_input(prompt, visible=False):
    try:
        if visible:
            return input(prompt)
        return getpass.getpass(prompt)
    except Exception:
        return input(prompt)


def open_application(name):
    apps = {
        "chatgpt": "https://chat.openai.com/",
        "youtube": "https://www.youtube.com/",
        "whatsapp": "https://web.whatsapp.com/",
        "chrome": "https://www.google.com/",
        "word": "winword",
        "powerpoint": "powerpnt",
    }
    key = name.lower()
    if key == "word" or key == "powerpoint":
        executable = "WINWORD.EXE" if key == "word" else "POWERPNT.EXE"
        possible_paths = [
            os.path.expandvars(
                r"%ProgramFiles%\Microsoft Office\root\Office16\\" + executable
            ),
            os.path.expandvars(
                r"%ProgramFiles(x86)%\Microsoft Office\root\Office16\\" + executable
            ),
            os.path.expandvars(
                r"%ProgramFiles%\Microsoft Office\Office16\\" + executable
            ),
            os.path.expandvars(
                r"%ProgramFiles(x86)%\Microsoft Office\Office16\\" + executable
            ),
        ]
        for p in possible_paths:
            if os.path.isfile(p):
                try:
                    subprocess.Popen([p])
                    return True
                except Exception:
                    pass
        try:
            subprocess.Popen([executable])
            return True
        except Exception:
            pass
        return False

    if key == "whatsapp":
        try:
            os.startfile("whatsapp://")
            return True
        except Exception:
            pass
        possible_paths = [
            os.path.expandvars(r"%LOCALAPPDATA%\WhatsApp\WhatsApp.exe"),
            os.path.expandvars(r"%PROGRAMFILES%\WhatsApp\WhatsApp.exe"),
            os.path.expandvars(r"%PROGRAMFILES(X86)%\WhatsApp\WhatsApp.exe"),
        ]
        for p in possible_paths:
            if p and os.path.isfile(p):
                try:
                    subprocess.Popen([p])
                    return True
                except Exception:
                    pass
        url = apps.get("whatsapp")
        try:
            webbrowser.open_new_tab(url)
            return True
        except Exception:
            return False

    url = apps.get(key)
    if not url:
        return False
    try:
        webbrowser.open_new_tab(url)
        return True
    except Exception:
        return False


def verify_password():
    attempts = 0
    locked_until = 0
    lockout_multiplier = 1
    show_password = False
    last_entry = ""

    while True:
        if time.time() < locked_until:
            remaining = int(locked_until - time.time())
            print(f"Locked. Try again in {remaining} seconds.")
            time.sleep(1)
            continue

        prompt_text = "Enter the PIN to proceed: "
        user_password = get_hidden_input(prompt_text, visible=show_password).strip()

        if user_password == "/toggle":
            show_password = not show_password
            state = "visible" if show_password else "hidden"
            speak(f"Password input is now {state}.")
            continue

        if user_password == "/show":
            if last_entry:
                speak(f"The last entry was {last_entry}")
            else:
                speak("No previous entry to show.")
            continue

        last_entry = user_password
        if last_entry.lower() == PASSWORD.lower():
            speak("PIN correct. Welcome back, Sir.")
            return True
        else:
            attempts += 1
            remaining_attempts = MAX_ATTEMPTS - attempts
            if attempts >= MAX_ATTEMPTS:
                lockout_duration = LOCKOUT_TIME * lockout_multiplier
                locked_until = time.time() + lockout_duration
                speak(
                    f"Incorrect PIN. Access denied for {int(lockout_duration)} seconds."
                )
                lockout_multiplier += 1
                attempts = 0
            else:
                speak(f"Incorrect PIN. {remaining_attempts} attempts remaining.")


def select_language():
    while True:
        lang = input("Select your language (or 'you know me'): ")
        if "you know me" in lang.lower():
            speak("In fact, I do.")
            return "en"
        else:
            speak("Invalid choice. Please try again.")


def get_user_choice():
    user_choice = ""
    while user_choice not in CHOICES:
        user_choice = input("Choose Scissors, Rock or Paper: ").strip()
        if user_choice not in CHOICES:
            speak("Invalid input. Please pay attention to the capitalization.")
    return user_choice


def play_game():
    speak("Sure! Let's play Scissors, Rock, Paper.")
    while True:
        user_choice = get_user_choice()
        computer_choice = choice(CHOICES)
        speak(f"You chose {user_choice}. I chose {computer_choice}.")

        if user_choice == computer_choice:
            result = "It's a draw."
        elif (
            (user_choice == "Scissors" and computer_choice == "Paper")
            or (user_choice == "Rock" and computer_choice == "Scissors")
            or (user_choice == "Paper" and computer_choice == "Rock")
        ):
            result = "You win! Well done."
        else:
            result = "I win this time."

        speak(result)
        play_again = input("Do you want to play again? (yes/no): ").strip().lower()
        if play_again != "yes":
            speak("Thank you for the game. Returning to chat.")
            break


def chat_loop():
    name = "Sir"
    speak(f"Hello {name}, I am online and ready to assist.")

    jokes = [
        "Why did the scarecrow win an award? Because he was outstanding in his field!",
        "Why don't scientists trust atoms? Because they make up everything!",
        "Why did the bicycle fall over? Because it was two-tired!",
        "I told my computer I needed a break, and now it won't stop sending me Kit-Kat ads!",
    ]

    joke_mode = False
    joke_index = 0

    while True:
        user_input = input("You: ").strip()
        if not user_input:
            continue
        s = re.sub(r"[^\w\s]", "", user_input).lower()

        # App Erkennung
        app_map = {
            "chatgpt": ["chatgpt", "chat gpt"],
            "youtube": ["youtube", "you tube"],
            "whatsapp": ["whatsapp"],
            "chrome": ["chrome", "browser"],
            "word": ["word"],
            "powerpoint": ["powerpoint"],
        }

        detected = None
        for key, names in app_map.items():
            if any(name in s for name in names):
                detected = key
                break

        if detected:
            speak(f"Opening {detected.capitalize()} for you, Sir.")
            open_application(detected)
            continue

        # Suche / Fragen
        is_question = user_input.endswith("?") or any(
            w in s for w in ["what", "how", "why", "who", "where", "can you"]
        )
        if is_question:
            speak("Searching the web for an answer.")
            search_query = urllib.parse.quote(user_input)
            webbrowser.open(f"https://www.google.com/search?q={search_query}")
            continue

        # Basis-Konversation
        if any(w in s for w in ("hello", "hi")):
            speak("Hello Sir. How can I help you today?")
        elif "joke" in s:
            joke_mode = True
            speak(jokes[joke_index])
            joke_index = (joke_index + 1) % len(jokes)
            speak("Would you like to hear another one?")
        elif any(w in s for w in ("play a game", "bored")):
            play_game()
        elif any(w in s for w in ("bye", "goodbye")):
            speak("Goodbye Sir. Systems shutting down.")
            break
        else:
            speak(
                "I'm not sure I understood that, but I can search it for you if it's a question."
            )


if __name__ == "__main__":
    print("J.A.R.V.I.S. INITIALIZING...")
    verify_password()
    select_language()
    chat_loop()
