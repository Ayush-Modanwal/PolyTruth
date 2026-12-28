import json
import numpy as np
import onnxruntime as ort
from flask import Flask, request, jsonify
import re
import traceback
from deep_translator import GoogleTranslator
from duckduckgo_search import DDGS

app = Flask(__name__)



# --- CONFIGURATION ---
MODEL_PATH = "polytruth_model.onnx"
VOCAB_PATH = "vocabulary.json"
INPUT_SIZE = 2000

print("--- RESTARTING: V25 (DEATH HOAX SPECIALIST) ---")

# --- LOAD RESOURCES ---
try:
    with open(VOCAB_PATH, 'r') as f:
        vocab = json.load(f)
    session = ort.InferenceSession(MODEL_PATH)
    input_name = session.get_inputs()[0].name
    print(f"DEBUG: Model Loaded.")
except Exception as e:
    print(f"CRITICAL ERROR LOADING RESOURCES: {e}")

# --- HELPER: VECTORIZER ---
def text_to_vector(text):
    if text is None: text = ""
    text = str(text).lower()
    text = re.sub(r'[^\w\s]', '', text) 
    tokens = text.split()
    vector = np.zeros(INPUT_SIZE, dtype=np.float32) 
    for token in tokens:
        if token in vocab:
            index = vocab[token]
            if index < INPUT_SIZE:
                vector[index] += 1.0
    return vector.reshape(1, INPUT_SIZE)

# --- NEW: V25 FACT CHECKER ---
def check_online_facts(query):
    try:
        print(f"\n--- FACT CHECKING START: '{query}' ---")
        lower_query = query.lower()
        death_keywords = ["died", "dead", "killed", "passes away", "death", "suicide", "passed away"]
        is_death_query = any(w in lower_query for w in death_keywords)
        
        # INDICATORS
        alive_context_indicators = [
            "alive", "safe", "fine", "not dead", "doing well", "hospitalized", 
            "threat", "security", "police", "bishnoi", "gang", "arrest", 
            "received message", "y+", "lawrence", "firing", "house", "hoax", "fake", "rumor",
            "death threat", "threatening email", "mumbai police"
        ]

        results = []
        with DDGS() as ddgs:
            # Attempt 1: Full Query
            print(f"DEBUG: Search 1 -> '{query}'")
            results.extend(list(ddgs.text(query, max_results=5)))
            
            # Attempt 2: Specific "Death Hoax" check if applicable
            if is_death_query:
                # Extract name roughly
                clean_name = lower_query
                for word in ["indian", "actor", "died", "dead", "killed", "famous"]:
                    clean_name = clean_name.replace(word, "")
                clean_name = clean_name.strip()
                
                if len(clean_name) > 2:
                    search_2 = f"{clean_name} death hoax"
                    print(f"DEBUG: Search 2 (Hoax Check) -> '{search_2}'")
                    results.extend(list(ddgs.text(search_2, max_results=5)))

        if not results:
            print("DEBUG: No online results found. (Check Internet/Rate Limit)")
            return None 
            
        print(f"DEBUG: Scanning {len(results)} total results...")

        for r in results:
            title = r['title'].lower()
            body = r['body'].lower()
            text_blob = title + " " + body
            
            # DEBUG: Print titles to verify search is working
            # print(f"   -> Found Article: {title[:50]}...")

            if is_death_query:
                # CHECK: Conflict Context
                for k in alive_context_indicators:
                    if k in text_blob:
                        print(f"      >>> MATCH (Conflict Found)! News mentions '{k}'. Source: '{r['title']}'")
                        return {
                            "label": "Fake", 
                            "confidence": 99.0, 
                            "message": f"Fact Check: Contradicted by news reports about '{k}'. Source: '{r['title']}'"
                        }
            
            # General Hoax Check
            if "hoax" in text_blob or "fake news" in text_blob or "fact check" in text_blob:
                 return {
                    "label": "Fake", 
                    "confidence": 98.0, 
                    "message": f"Fact Check: Flagged as fake/hoax by sources. Source: '{r['title']}'"
                }

        print("DEBUG: No evidence found in search results.")
        return None 
        
    except Exception as e:
        print(f"Fact Check Error: {e}")
        return None

# --- API ROUTE ---
@app.route('/predict', methods=['POST'])
def predict():
    try:
        data = request.get_json()
        content = data.get('content', '')
        language = data.get('language', 'en')
        
        # 1. TRANSLATION
        if language != 'en':
            try:
                translated = GoogleTranslator(source='auto', target='en').translate(content)
                if translated: content = translated
            except: pass

        # 2. ONLINE FACT CHECK
        fact_result = check_online_facts(content)
        if fact_result:
            return jsonify(fact_result)

        # 3. AI STYLE CHECK (Fallback)
        input_data = text_to_vector(content)
        outputs = session.run(None, {input_name: input_data})
        result = outputs[0]
        flat_result = result.flatten()
        
        if len(flat_result) > 1:
            val_real = float(flat_result[0])
            val_fake = float(flat_result[1])
            if val_fake > val_real:
                label = "Fake"
                confidence = val_fake
            else:
                label = "Real"
                confidence = val_real
        else:
            score = float(flat_result[0])
            if score > 0.5:
                label = "Fake"
                confidence = score
            else:
                label = "Real"
                confidence = 1.0 - score

        if confidence <= 1.0: confidence *= 100

        return jsonify({
            "label": label, 
            "confidence": round(confidence, 2), 
            "message": "Analyzed by Writing Style (AI)"
        })

    except Exception as e:
        return jsonify({"label": "Error", "message": str(e)}), 200

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)