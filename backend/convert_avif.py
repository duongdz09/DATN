import sys
from PIL import Image
import pillow_avif

def convert(input_path, output_path):
    try:
        img = Image.open(input_path)
        img.save(output_path, "PNG")
        print(f"Successfully converted {input_path} to {output_path}")
        return True
    except Exception as e:
        print(f"Error during conversion: {e}")
        return False

if __name__ == "__main__":
    if len(sys.argv) < 3:
        print("Usage: python convert_avif.py <input_path> <output_path>")
        sys.exit(1)
    
    input_p = sys.argv[1]
    output_p = sys.argv[2]
    
    success = convert(input_p, output_p)
    if not success:
        sys.exit(1)
