name=input("Enter name: ")
print("Hello", name)
print("How are you?")
print("1 = I feel very good.")
print("2 = I feel good.")
print("3 = I feel ok.")
print("4 = I don't feel so good.")
print("5 = I feel bad.")
print("6 = I feel very bad.")
import random
import re
def respond_to_statement(statement):
    if re.match(r"1", statement, re.IGNORECASE):
        return "That's wonderful :D"
    if re.match(r"2", statement, re.IGNORECASE):
        return "That's nice ;)"
    if re.match(r"3", statement, re.IGNORECASE):
        return "That's good :)"
    elif re.match(r"4", statement, re.IGNORECASE):
        return "Oh, I'm sorry"
    if re.match(r"5", statement, re.IGNORECASE):
        return "I am very sorry. I hope you feel better soon"
    elif re.match(r"6", statement, re.IGNORECASE):
        return "That's bad. I would love to help you, but I'm just a programm. There's nothing I can do :("
    else:
        return "Sorry, I don't understand that statement."

# Test the function
user_input = input("Enter a statement: ")
response = respond_to_statement(user_input)
print(response)

print(" ")
print(" ")
print("Let us play a game.") 
print(" ")

import random

def get_computer_choice():
    """Generates the computer's choice: Scissors, Stone or Paper."""
    choices = ["Scissors", "Stone", "Paper"]
    return random.choice(choices)

def get_user_choice():
    """Asks the user about their choice."""
    choices = ["Scissors", "Stone", "Paper"]
    user_choice = input("Choose Scissors, Stone or Paper \n(Please pay attention to the capitalization!):")
    "(Please pay attention to the capitalization!):"
    while user_choice not in choices:
        print("Invalid input. Please choose again.")
        user_choice = input("Choose Scissors, Stone or Paper \n(Please pay attention to the capitalization!):")
    return user_choice

def determine_winner(user_choice, computer_choice):
    """Determines the winner based on the rules of Scissors, Stone, Paper."""
    if user_choice == computer_choice:
        return "Draw"
    elif (user_choice == "Scissors" and computer_choice == "Paper") or \
         (user_choice == "Stone" and computer_choice == "Scissors") or \
         (user_choice == "Paper" and computer_choice == "Stone"):
        return "You win!"
    else:
        return "Computer wins!"

def play_game():
    """Main function that starts the game."""
    print("Welcome to Scissors, Stone, Paper!")
    while True:
        user_choice = get_user_choice()
        computer_choice = get_computer_choice()
        print(f"You choose: {user_choice}")
        print(f"Computer has chosen: {computer_choice}")
        result = determine_winner(user_choice, computer_choice)
        print(result)
        
        play_again = input("Do you want to play again? (yes/no): ").lower()
        if play_again != "yes":
            print("Thank you for playing! Goodbye!")
            break

if __name__ == "__main__":
    play_game()