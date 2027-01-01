import os
import zipfile

OUTPUT_ZIP = "vegaplay-android-wrapper.zip"
EXCLUDE_DIRS = {".git", ".gradle", "build", "__pycache__"}
EXCLUDE_FILES = {OUTPUT_ZIP, "release.keystore"}

def main():
    root_dir = os.path.dirname(os.path.abspath(__file__))
    zip_path = os.path.join(root_dir, OUTPUT_ZIP)
    count = 0

    with zipfile.ZipFile(zip_path, "w", zipfile.ZIP_DEFLATED) as zf:
        for dirpath, dirnames, filenames in os.walk(root_dir):
            dirnames[:] = [d for d in dirnames if d not in EXCLUDE_DIRS]
            for filename in filenames:
                if filename in EXCLUDE_FILES:
                    continue
                full_path = os.path.join(dirpath, filename)
                rel_path = os.path.relpath(full_path, root_dir)
                zf.write(full_path, rel_path)
                count += 1

    print(f"Created {OUTPUT_ZIP} with {count} files.")

if __name__ == "__main__":
    main()
