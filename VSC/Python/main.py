from random import choice
import time
import re
import getpass
import webbrowser
import os
import subprocess
import shutil

CHOICES = ["Scissors", "Rock", "Paper"]
PASSWORD = "i am the best"
MAX_ATTEMPTS = 5
LOCKOUT_TIME = 60  # seconds

def get_hidden_input(prompt, visible=False):
    """Read a password; if visible=True, use plain input so the user can see what they type."""
    try:
        if visible:
            return input(prompt)
        return getpass.getpass(prompt)
    except Exception:
        return input(prompt)

def open_application(name):
    """Open a known web application or native app on Windows. Returns True on success."""
    apps = {
        "chatgpt": "https://chat.openai.com/",
        "youtube": "https://www.youtube.com/",
        "whatsapp": "https://web.whatsapp.com/",
        "chrome": "https://www.google.com/",
        "word": "winword",
        "powerpoint": "powerpnt"
    }

    key = name.lower()
    # Special handling for Word and PowerPoint: try native app
    if key == "word" or key == "powerpoint":
        executable = "WINWORD.EXE" if key == "word" else "POWERPNT.EXE"
        possible_paths = [
            os.path.expandvars(r"%ProgramFiles%\Microsoft Office\root\Office16\\" + executable),
            os.path.expandvars(r"%ProgramFiles(x86)%\Microsoft Office\root\Office16\\" + executable),
            os.path.expandvars(r"%ProgramFiles%\Microsoft Office\Office16\\" + executable),
            os.path.expandvars(r"%ProgramFiles(x86)%\Microsoft Office\Office16\\" + executable),
        ]
        for p in possible_paths:
            if os.path.isfile(p):
                try:
                    subprocess.Popen([p])
                    return True
                except Exception:
                    pass
        # Fallback: try to use subprocess with just the executable name
        try:
            subprocess.Popen([executable])
            return True
        except Exception:
            pass
        return False
    
    # Special handling for WhatsApp: try native app before falling back to web
    if key == "whatsapp":
        # 1) Try whatsapp URL scheme (if registered)
        try:
            os.startfile("whatsapp://")
            return True
        except Exception:
            pass

        # 2) Try common install locations for WhatsApp desktop
        possible_paths = [
            os.path.expandvars(r"%LOCALAPPDATA%\WhatsApp\WhatsApp.exe"),
            os.path.expandvars(r"%PROGRAMFILES%\WhatsApp\WhatsApp.exe"),
            os.path.expandvars(r"%PROGRAMFILES(X86)%\WhatsApp\WhatsApp.exe"),
            # Windows Store / Appx packages vary; user can add their path if needed
        ]
        for p in possible_paths:
            if p and os.path.isfile(p):
                try:
                    subprocess.Popen([p])
                    return True
                except Exception:
                    pass

        # 3) Try to locate an executable via PATH
        for cmd in ("WhatsApp.exe", "whatsapp"):
            path = shutil.which(cmd)
            if path:
                try:
                    subprocess.Popen([path])
                    return True
                except Exception:
                    pass

        # 4) Fallback to web WhatsApp
        url = apps.get("whatsapp")
        try:
            webbrowser.open_new_tab(url)
            return True
        except Exception:
            return False

    # Default behavior for other apps: open mapped URL
    url = apps.get(key)
    if not url:
        return False
    try:
        webbrowser.open_new_tab(url)
        return True
    except Exception:
        return False

def verify_password():
    """Prompt user for password until correct. Lock out after 5 failed attempts. Lockout time increases each time.
    Special commands:
      /toggle - switch between hidden and visible input for the next prompt (does not count as an attempt)
      /show   - reveal the last entered password (does not count as an attempt)
    """
    attempts = 0
    locked_until = 0
    lockout_multiplier = 1
    show_password = False
    last_entry = ""

    while True:
        # Check if user is locked out
        if time.time() < locked_until:
            remaining = int(locked_until - time.time())
            print(f"Too many failed attempts. Try again in {remaining} seconds.\n")
            time.sleep(1)
            continue

        prompt_text = "Enter the PIN to proceed: "
        user_password = get_hidden_input(prompt_text, visible=show_password).strip()

        # allow toggling visibility without counting as an attempt
        if user_password == "/toggle":
            show_password = not show_password
            state = "visible" if show_password else "hidden"
            print(f"Password input is now {state}.\n")
            # if switching to visible, show last attempt so user can see what they previously typed
            if show_password and last_entry:
                print(f"Last entered: {last_entry}\n")
            continue

        # allow revealing the last attempt without counting as an attempt
        if user_password == "/show":
            if last_entry:
                print(f"Last entered: {last_entry}\n")
            else:
                print("No previous entry to show.\n")
            continue

        last_entry = user_password

        if last_entry.lower() == PASSWORD.lower():
            print("PIN correct! Welcome!\n")
            return True
        else:
            attempts += 1
            remaining_attempts = MAX_ATTEMPTS - attempts
            
            if attempts >= MAX_ATTEMPTS:
                lockout_duration = LOCKOUT_TIME * lockout_multiplier
                locked_until = time.time() + lockout_duration
                print(f"Incorrect PIN. You are locked out for {int(lockout_duration)} seconds.\n")
                lockout_multiplier += 1
                attempts = 0
            else:
                print(f"Incorrect PIN. {remaining_attempts} attempts remaining.\n")

def select_language():
    """Ask user to select their preferred language."""
    while True:
        lang = input("Select your language:")
        if "you know me" in lang.lower():
            print("In fact, I do.\n")
            return "en"
        else:
            print("Invalid choice. Please try again.\n")

def get_user_choice():
    """Prompt until the user gives a valid choice (case-sensitive per original prompt)."""
    user_choice = ""
    while user_choice not in CHOICES:
        user_choice = input("Choose Scissors, Rock or Paper\n(Please pay attention to the capitalization!): ").strip()
        if user_choice not in CHOICES:
            print("Invalid input. Please choose again.")
    return user_choice

def get_computer_choice():
    return choice(CHOICES)

def determine_winner(user_choice, computer_choice):
    """Determines the winner based on the rules of Scissors, Rock, Paper."""
    if user_choice == computer_choice:
        return "Draw"
    elif (user_choice == "Scissors" and computer_choice == "Paper") or \
         (user_choice == "Rock" and computer_choice == "Scissors") or \
         (user_choice == "Paper" and computer_choice == "Rock"):
        return "You win!"
    else:
        return "Computer wins!"

def play_game():
    """Main function that starts the game and returns to chat when finished."""
    print("Sure! Let's play Scissors, Rock, Paper.")
    print("Welcome to Scissors, Rock, Paper!")
    while True:
        user_choice = get_user_choice()
        computer_choice = get_computer_choice()
        print(f"You chose: {user_choice}")
        print(f"Computer has chosen: {computer_choice}")
        result = determine_winner(user_choice, computer_choice)
        print(result)
        
        play_again = input("Do you want to play again? (yes/no): ").strip().lower()
        if play_again != "yes":
            print("Thank you for playing! Returning to chat.")
            break

def chat_loop():
    name = "Sir"
    print(f"Hello {name}")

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
        "Why did the coffee file a police report? It got mugged.",
        "My brain is like the Bermuda Triangle: information goes in and then it's never found again.",
        "My brain is like the internet: I get lost in it.",
        "Why did the picture go to jail? Because it was framed.",
        "Mybrain is like my browser: 19 tabs are open, 3 are frozen and I have no idea where the music is coming from.",
        "I told my wife she was drawing her eyebrows too high. She looked surprised.",
        "I told my chemistry teacher I didn't understand the concept of atoms. He said, 'That makes up everything.'",
        "I told my chemistry teacher a joke... There was no reaction."
    ]
    joke_mode = False
    joke_index = 0

    while True:
        user_input = input("You: ").strip()
        if not user_input:
            continue

        s = re.sub(r'[^\w\s]', '', user_input).lower()

        # handle requests to open apps (chatgpt, youtube, chrome, whatsapp, word, powerpoint)
        app_map = {
            "chatgpt": ["chatgpt", "chat gpt"],
            "youtube": ["youtube", "you tube"],
            "whatsapp": ["whatsapp", "what s app", "whatapp"],
            "chrome": ["chrome", "google chrome", "browser"],
            "word": ["word", "microsoft word"],
            "powerpoint": ["powerpoint", "power point", "presentation"]
        }
        detected = None
        # if user used an explicit launch verb or simply typed an app name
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

        # If we're currently in joke mode, handle yes/another/sure/no to progress or stop jokes.
        if joke_mode:
            if any(w in s for w in ("yes", "another", "sure")):
                if joke_index < len(jokes):
                    print(jokes[joke_index] + "\n")
                    joke_index += 1
                    if joke_index < len(jokes):
                        print("Want to hear another joke?")
                    else:
                        print("No more jokes for now.\n")
                        joke_mode = False
                else:
                    print("No more jokes for now.\n")
                    joke_mode = False
                continue
            if "no" in s:
                print("Alright, no more jokes for now.\n")
                joke_mode = False
                continue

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
            break
        elif "play a game" in s or "play game" in s or "let's play" in s or "lets play" in s or "bored" in s:
            play_game()
        elif "was fun" in s or "enjoyed" in s or "cool" in s:
            print("I'm glad you had fun!\n")
        elif "you are smart" in s or "you are clever" in s:
            print("Thank you! I'm here to help.\n")
        elif any(w in s for w in ("dumb", "stupid", "idiot", "trash")) and "you" in s:
            print("I'm sorry if I disappointed you. I'll try to do better.\n")
        elif "okay" in s or "ok" in s or "alright" in s:
            print("Great!\n")
        elif "joke" in s:
            # start joke mode and show the first joke
            joke_mode = True
            joke_index = 0
            if joke_index < len(jokes):
                print(jokes[joke_index] + "\n")
                joke_index += 1
                if joke_index < len(jokes):
                    print("Want to hear another joke?")
                else:
                    print("No more jokes for now.\n")
                    joke_mode = False
        elif "no" in s:
            print("Alright, no more jokes for now.\n")
        elif "lame" in s or "bad joke" in s:
            print("I'm sorry, I'll try more next time.\n")
        else:
            print("I didn't understand you.")

if __name__ == "__main__":
    print("J.A.R.V.I.S. ONLINE\n\n(Type /toggle to show/hide input for the next prompt, /show to reveal the last entered password)\n")
    verify_password()
    select_language()
    chat_loop()