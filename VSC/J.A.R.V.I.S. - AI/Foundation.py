import os
import pyttsx3
import speech_recognition as sr
from groq import Groq

# Initialize local Text-to-Speech Engine
tts = pyttsx3.init()
tts.setProperty('rate', 190)  # Adjust speech rate

def speak(text):
    """Converts text to spoken audio."""
    print(f"J.A.R.V.I.S.: {text}")
    tts.say(text)
    tts.runAndWait()

def listen():
    """Captures voice input from the microphone."""
    recognizer = sr.Recognizer()
    with sr.Microphone() as source:
        print("\nListening...")
        recognizer.adjust_for_ambient_noise(source, duration=0.5)
        try:
            audio = recognizer.listen(source, timeout=5)
            text = recognizer.recognize_google(audio)
            print(f"You: {text}")
            return text
        except Exception:
            return ""

def main():
    client = Groq(api_key=os.environ.get("GROQ_API_KEY"))
    speak("Systems online. How can I assist you, sir?")
    
    while True:
        user_input = listen()
        if not user_input:
            continue
        
        if "power down" in user_input.lower() or "exit" in user_input.lower():
            speak("Shutting down core protocols.")
            break

        # Send prompt to the LLM Brain
        response = client.chat.completions.create(
            model="llama-3.1-8b-instant",
            messages=[
                {"role": "system", "content": "You are J.A.R.V.I.S., a witty, highly capable AI assistant. Keep responses concise and conversational."},
                {"role": "user", "content": user_input}
            ]
        )
        
        reply = response.choices[0].message.content
        speak(reply)

if __name__ == "__main__":
    main()
    