from pathlib import Path
import tensorflow as tf

model_path = Path("models/skin_cancer_model.h5")

print("\nMODEL FILE EXISTS:", model_path.exists())

if not model_path.exists():
    raise FileNotFoundError(model_path.resolve())

model = tf.keras.models.load_model(
    model_path,
    compile=False
)

print("\n========== MODEL DETAILS ==========")
print("Model path:", model_path.resolve())
print("Input shape:", model.input_shape)
print("Output shape:", model.output_shape)

print("\n========== MODEL LAYERS ==========")

for index, layer in enumerate(model.layers):
    print(
        index,
        layer.name,
        layer.__class__.__name__,
        getattr(layer, "output_shape", "Not available")
    )

print("\n========== FINAL ACTIVATION ==========")

try:
    print(model.layers[-1].activation.__name__)
except Exception:
    print("Could not identify activation")

print("\n========== RESCALING LAYERS ==========")

for layer in model.layers:
    if isinstance(layer, tf.keras.layers.Rescaling):
        print("Scale:", layer.scale)
        print("Offset:", layer.offset)

print("\n========== MODEL TEST ==========")

import numpy as np

height = int(model.input_shape[1])
width = int(model.input_shape[2])

test_image = np.zeros((1, height, width, 3), dtype=np.float32)

prediction = model.predict(test_image, verbose=0)

print("Output:", prediction)
print("Predicted index:", int(np.argmax(prediction)))
print("\n========== COMPLETE LAYER CONFIGURATION ==========")

for i, layer in enumerate(model.layers):
    print(f"\nLayer {i}: {layer.name}")
    print("Type:", layer.__class__.__name__)

    if isinstance(layer, tf.keras.layers.Rescaling):
        print("Scale:", layer.scale)
        print("Offset:", layer.offset)

print("\n========== MODEL SUMMARY ==========")
model.summary()