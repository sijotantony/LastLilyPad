from pathlib import Path
root=Path(__file__).resolve().parents[3]
s=(root/'Assets/Scripts/Pond.cs').read_text().replace("bool ","boolean ").replace("string","String")
s=s.replace('System.Math.', 'Math.').replace('Math.Sin','Math.sin').replace('Math.Cos','Math.cos').replace('Math.Sqrt','Math.sqrt')
Path(__file__).with_name('Pond.java').write_text('package com.sijot.thelastlilypad;\n'+s)
import shutil
for f in (root/'Assets/Resources/PondAudio').glob('*.wav'):
 shutil.copyfile(f,Path(__file__).parent/'res/raw'/f.name)
