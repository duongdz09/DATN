import sys
import os

def remove_bg(input_path, output_path):
    try:
        from rembg import remove
        from PIL import Image
    except ImportError as e:
        print(f"Required libraries not installed: {str(e)}")
        sys.exit(1)
        
    try:
        if not os.path.exists(input_path):
            print(f"Input file not found: {input_path}")
            sys.exit(1)
            
        print(f"Removing background: {input_path} -> {output_path}")
        input_img = Image.open(input_path)
        output_img = remove(input_img)
        
        # Auto-crop to non-transparent bounding box to remove empty margins
        bbox = output_img.getbbox()
        if bbox:
            output_img = output_img.crop(bbox)
        
        # Ensure target directory exists
        out_dir = os.path.dirname(output_path)
        if out_dir and not os.path.exists(out_dir):
            os.makedirs(out_dir, exist_ok=True)
            
        output_img.save(output_path, "PNG")
        print("Background removed successfully!")
    except Exception as e:
        print(f"Error during background removal: {str(e)}")
        sys.exit(1)

if __name__ == "__main__":
    if len(sys.argv) < 3:
        print("Usage: python remove_background.py <input_path> <output_path>")
        sys.exit(1)
    remove_bg(sys.argv[1], sys.argv[2])
