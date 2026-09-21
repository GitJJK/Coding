from random import choice
import re

CHOICES = ["Scissors", "Rock", "Paper"]
CHOICES_DE = ["Schere", "Stein", "Papier"]

def select_language():
    """Ask user to select their preferred language."""
    while True:
        lang = input("Select your language / Wähle deine Sprache:\n1. English\n2. Deutsch\nChoice (1 or 2): ").strip()
        if lang in ("1", "English"):
            return "en"
        elif lang in ("2", "Deutsch", "German"):
            return "de"
        else:
            print("Invalid choice. Please try again.\n")

def get_user_choice(lang):
    """Prompt until the user gives a valid choice."""
    choices = CHOICES if lang == "en" else CHOICES_DE
    prompt_text = "Choose Scissors, Rock or Paper\n(Please pay attention to the capitalization!): " if lang == "en" else "Wähle Schere, Stein oder Papier\n(Bitte beachte die Großschreibung!): "
    invalid_text = "Invalid input. Please choose again." if lang == "en" else "Ungültige Eingabe. Bitte versuche es erneut."
    
    user_choice = ""
    while user_choice not in choices:
        user_choice = input(prompt_text).strip()
        if user_choice not in choices:
            print(invalid_text)
    return user_choice

def get_computer_choice(lang):
    return choice(CHOICES if lang == "en" else CHOICES_DE)

def determine_winner(user_choice, computer_choice, lang):
    """Determines the winner based on the rules of Scissors, Rock, Paper."""
    choices = CHOICES if lang == "en" else CHOICES_DE
    if user_choice == computer_choice:
        return "Draw" if lang == "en" else "Unentschieden"
    elif (user_choice == choices[0] and computer_choice == choices[2]) or \
         (user_choice == choices[1] and computer_choice == choices[0]) or \
         (user_choice == choices[2] and computer_choice == choices[1]):
        return "You win!" if lang == "en" else "Du gewinnst!"
    else:
        return "Computer wins!" if lang == "en" else "Computer gewinnt!"

def play_game(lang):
    """Main function that starts the game and returns to chat when finished."""
    if lang == "en":
        print("Sure! Let's play Scissors, Rock, Paper.")
        print("Welcome to Scissors, Rock, Paper!")
    else:
        print("Klar! Lass uns Schere, Stein, Papier spielen.")
        print("Willkommen zu Schere, Stein, Papier!")
    
    while True:
        user_choice = get_user_choice(lang)
        computer_choice = get_computer_choice(lang)
        
        chose_text = "You chose: " if lang == "en" else "Du hast gewählt: "
        comp_text = "Computer has chosen: " if lang == "en" else "Computer hat gewählt: "
        
        print(f"{chose_text}{user_choice}")
        print(f"{comp_text}{computer_choice}")
        result = determine_winner(user_choice, computer_choice, lang)
        print(result)
        
        again_prompt = "Do you want to play again? (yes/no): " if lang == "en" else "Möchtest du nochmal spielen? (ja/nein): "
        play_again = input(again_prompt).strip().lower()
        
        if play_again not in ("yes", "ja", "y", "j"):
            returning_text = "Thank you for playing! Returning to chat." if lang == "en" else "Danke fürs Spielen! Zurück zum Chat."
            print(returning_text)
            break

def chat_loop(lang):
    """Main chat function in selected language."""
    # ask for the user's name and ensure it's not empty
    name_prompt = "What's your name? " if lang == "en" else "Wie heißt du? "
    name = ""
    while not name:
        name = input(name_prompt).strip()
    
    hello_text = f"Hello {name}" if lang == "en" else f"Hallo {name}"
    print(hello_text)

    if lang == "en":
        jokes = [
            "Why did the scarecrow win an award? Because he was outstanding in his field!",
            "Why don't scientists trust atoms? Because they make up everything!",
            "Why did the bicycle fall over? Because it was two-tired!",
            "Why did the math book look sad? Because it had too many problems!",
            "Why did the electron go to therapy? Because it was feeling negative!",
            "I told my computer I needed a break, and now it won't stop sending me Kit-Kat ads!",
            "I burned 2000 calories today... cause I forgot the pizza in the oven!",
            "Why did the computer go to the doctor? Because it had a virus!",
            "I told my dad to embrace his mistakes. He cried. Then he hugged my sister and me.",
            "I told my dad I was cold... He said to go stand in the corner. It's 90 degrees there!",
            "Why don't programmers like nature? It has too many bugs.",
            "Parallel lines have so much in common. It's a shame they'll never meet.",
            "Why did the sun go to school? To get a little brighter!",
            "Why did the cookie go to the hospital? Because he felt crummy.",
            "Why did the golfer bring two pairs of pants? In case he got a hole in one.",
            "Why did the tomato turn red? Because it saw the salad dressing!",
            "Why did the computer show up at work late? It had a hard drive.",
            "Why did the coffee file a police report? It got mugged.",
            "My brain is like the Bermuda Triangle: information goes in and then it's never found again.",
            "My brain is like the internet: I get lost in it.",
            "Why did the picture go to jail? Because it was framed.",
            "My brain is like my browser: 19 tabs are open, 3 are frozen and I have no idea where the music is coming from.",
            "I told my wife she was drawing her eyebrows too high. She looked surprised.",
            "I told my chemistry teacher I didn't understand the concept of atoms. He said, 'That makes up everything.'",
            "I told my chemistry teacher a joke... There was no reaction."
        ]
    else:
        jokes = [
            "Warum werden Geologen nie überheblich?.. Weil sie immer auf dem Boden der Tatsachen bleiben!",
            "Warum trauen Wissenschaftler Atomen nicht? Weil sie alles erfinden!",
            "Warum wollte der Astrnom kein Date mit der Astronautin? Weil er dachte, sie sei abgehoben!",
            "Warum war das Mathebuch traurig? Weil es zu viele Probleme hatte!",
            "Warum ist das Elektron zur Therapie gegangen? Weil es sich negativ fühlte!",
            "Ich habe heute 2000 Kalorien verbrannt... weil ich die Pizza im Ofen vergessen habe!",
            "Warum ist der Computer zum Arzt gegangen? Weil er einen Virus hatte!",
            "Ich sagte meinem Dad, er soll seine Fehler akzeptieren. Er weinte. Dann umarmte er meine Schwester und mich.",
            "Ich sagte meinem Dad, mir ist kalt... Er sagte, geh in die Ecke. Dort sind es 90 Grad!",
            "Warum mögen Programmierer die Natur nicht? Sie hat zu viele Bugs.",
            "Parallele Linien haben so viel gemeinsam. Schade, dass sie sich nie treffen!",
            "Mein Gehirn ist wie das Bermuda-Dreieck: Informationen gehen hinein und werden nie wieder gefunden.",
            "Mein Gehirn ist wie mein Browser: 19 Tabs sind offen, 3 sind eingefroren und ich habe keine Ahnung, woher die Musik kommt.",
            "Ich sagte meiner Frau, sie zieht ihre Augenbrauen zu hoch. Sie sah überrascht aus.",
            "Ich erzählte meinem Chemielehrer einen Witz... Es gab keine Reaktion."
        ]

    joke_mode = False
    joke_index = 0

    auto_start_jokes = False  # set to True to automatically start telling jokes on entry

    # optional: start telling jokes immediately
    if auto_start_jokes:
        joke_mode = True
        if joke_index < len(jokes):
            print(jokes[joke_index] + "\n")
            joke_index += 1
            if joke_index < len(jokes):
                print("Want to hear another joke?")

    while True:
        user_input = input(f"{name}: ").strip()
        if not user_input:
            continue

        s = re.sub(r'[^\w\s]', '', user_input).lower()

        # If we're currently in joke mode, handle yes/another/sure/no to progress or stop jokes.
        if joke_mode:
            yes_triggers = ("yes", "another", "sure", "y", "ja", "noch", "j") if lang == "en" else ("ja", "noch", "j", "yes", "another", "sure", "y")
            no_triggers = ("no", "stop", "quit", "nein", "stopp", "n") if lang == "en" else ("nein", "stopp", "n", "no", "stop", "quit")
            
            if any(w in s for w in yes_triggers):
                if joke_index < len(jokes):
                    print(jokes[joke_index] + "\n")
                    joke_index += 1
                    if joke_index < len(jokes):
                        another_text = "Want to hear another joke?" if lang == "en" else "Möchtest du noch einen Witz hören?"
                        print(another_text)
                    else:
                        no_more_text = "No more jokes for now.\n" if lang == "en" else "Keine weiteren Witze für jetzt.\n"
                        print(no_more_text)
                        joke_mode = False
                else:
                    no_more_text = "No more jokes for now.\n" if lang == "en" else "Keine weiteren Witze für jetzt.\n"
                    print(no_more_text)
                    joke_mode = False
                continue
            if any(w in s for w in no_triggers):
                stop_text = "Alright, no more jokes for now.\n" if lang == "en" else "Okay, keine weiteren Witze für jetzt.\n"
                print(stop_text)
                joke_mode = False
                continue

        # triggers that start joke mode
        joke_triggers = ("joke", "jokes", "tellmeajoke", "tellajoke") if lang == "en" else ("witz", "witze", "sagmirenenwitz", "sagenwitz")
        if any(w in s for w in joke_triggers):
            joke_mode = True
            joke_index = 0
            if joke_index < len(jokes):
                print(jokes[joke_index] + "\n")
                joke_index += 1
                if joke_index < len(jokes):
                    another_text = "Want to hear another joke?" if lang == "en" else "Möchtest du noch einen Witz hören?"
                    print(another_text)
                else:
                    no_more_text = "No more jokes for now.\n" if lang == "en" else "Keine weiteren Witze für jetzt.\n"
                    print(no_more_text)
                    joke_mode = False
            continue

        if any(w in s for w in (("hello", "hi") if lang == "en" else ("hallo", "hi"))):
            how_are_text = f"How are you, {name}?" if lang == "en" else f"Wie geht es dir, {name}?"
            print(how_are_text)
        elif ("fine" in s or "good" in s) and "and" in s and "you" in s:
            thanks_text = "That's great. Thanks for asking, but I'm just a machine.\n" if lang == "en" else "Das ist großartig. Danke der Nachfrage, aber ich bin nur eine Maschine.\n"
            print(thanks_text)
        elif "how" in s and "you" in s:
            machine_text = "I'm a machine. I can't feel anything, but thank you." if lang == "en" else "Ich bin eine Maschine. Ich kann nichts spüren, aber danke."
            print(machine_text)
        elif ("fine" in s or "good" in s) if lang == "en" else ("gut" in s or "ganz gut" in s or "fine" in s or "good" in s):
            print("That's great :)\n" if lang == "en" else "Das ist großartig :)\n")
        elif ("not good" in s or "bad" in s) if lang == "en" else ("nicht gut" in s or "schlecht" in s or "bad" in s):
            print("I'm sorry to hear that :(\n" if lang == "en" else "Es tut mir leid, das zu hören :(\n")
        elif any(w in s for w in (("thank you", "thanks") if lang == "en" else ("danke", "vielen dank"))):
            print("You're welcome!\n" if lang == "en" else "Gerne!\n")
        elif "please" in s if lang == "en" else "bitte" in s:
            print("No problem!\n" if lang == "en" else "Kein Problem!\n")
        elif any(w in s for w in (("bye", "goodbye", "see you", "see ya") if lang == "en" else ("tschüss", "auf wiedersehen", "bis bald", "bye"))):
            goodbye_text = f"Goodbye {name}! Have a nice day!" if lang == "en" else f"Auf Wiedersehen {name}! Einen schönen Tag noch!"
            print(goodbye_text)
            break
        elif any(w in s for w in (("play a game", "play game", "let's play", "lets play", "bored") if lang == "en" else ("spiel ein spiel", "spielen", "lass uns spielen", "mir ist langweilig"))):
            play_game(lang)
        elif any(w in s for w in (("was fun", "enjoyed", "cool") if lang == "en" else ("war spaß", "spaß gehabt", "cool"))):
            print("I'm glad you had fun!\n" if lang == "en" else "Es freut mich, dass du Spaß hattest!\n")
        elif any(w in s for w in (("you are smart", "you are clever") if lang == "en" else ("du bist klug", "du bist intelligent"))):
            print("Thank you! I'm here to help.\n" if lang == "en" else "Danke! Ich bin hier um zu helfen.\n")
        elif ("you" in s) and any(w in s for w in (("dumb", "stupid", "idiot", "trash") if lang == "en" else ("dumm", "blöd", "idiot", "müll"))):
            print("I'm sorry if I disappointed you. I'll try to do better.\n" if lang == "en" else "Es tut mir leid, wenn ich dich enttäuscht habe. Ich werde es besser versuchen.\n")
        elif any(w in s for w in (("okay", "ok", "alright") if lang == "en" else ("okay", "ok", "alles klar"))):
            print("Great!\n" if lang == "en" else "Großartig!\n")
        elif any(w in s for w in (("lame", "bad joke") if lang == "en" else ("blöd", "schlechter witz"))):
            print("I'm sorry, I'll try more next time.\n" if lang == "en" else "Es tut mir leid, ich werde nächstes Mal besser versuchen.\n")
        else:
            print("I didn't understand you." if lang == "en" else "Das habe ich nicht verstanden.")

if __name__ == "__main__":
    lang = select_language()
    chat_loop(lang)