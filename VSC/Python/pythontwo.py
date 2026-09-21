import random

def get_computer_choice():
    """Generiert die Wahl des Computers: Schere, Stein oder Papier."""
    choices = ["Schere", "Stein", "Papier"]
    return random.choice(choices)

def get_user_choice():
    """Fragt den Benutzer nach seiner Wahl."""
    choices = ["Schere", "Stein", "Papier"]
    user_choice = input("Wähle Schere, Stein oder Papier: ")
    while user_choice not in choices:
        print("Ungültige Eingabe. Bitte wähle erneut.")
        user_choice = input("Wähle Schere, Stein oder Papier: ")
    return user_choice

def determine_winner(user_choice, computer_choice):
    """Bestimmt den Gewinner basierend auf den Regeln von Schere, Stein, Papier."""
    if user_choice == computer_choice:
        return "Unentschieden"
    elif (user_choice == "Schere" and computer_choice == "Papier") or \
         (user_choice == "Stein" and computer_choice == "Schere") or \
         (user_choice == "Papier" and computer_choice == "Stein"):
        return "Du gewinnst!"
    else:
        return "Computer gewinnt!"

def play_game():
    """Hauptfunktion, die das Spiel startet."""
    print("Willkommen bei Schere, Stein, Papier!")
    while True:
        user_choice = get_user_choice()
        computer_choice = get_computer_choice()
        print(f"Du hast gewählt: {user_choice}")
        print(f"Computer hat gewählt: {computer_choice}")
        result = determine_winner(user_choice, computer_choice)
        print(result)
        
        play_again = input("Möchtest du noch einmal spielen? (ja/nein): ").lower()
        if play_again != "ja":
            print("Danke fürs Spielen! Auf Wiedersehen!")
            break

if __name__ == "__main__":
    play_game()