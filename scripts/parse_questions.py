import json
import csv
import io

data = r"""Q. No.	Subject	Type	Question Text	Options	Correct Option	Integer/ Decimal Answer	Solution Text	Question Image	Option/ Explanation Image
1	Mathematics	MCQ	The largest n∈N such that 3n divides 50! is:	(A) 21, (B) 22, (C) 20, (D) 23 	(B)				
2	Mathematics	MCQ	For hyperbola H: a2x2​−b2y2​=1 with focus at (10​,0) and directrix x=10​9​. Find 9(e2+l). 	(A) 14, (B) 15, (C) 240, (D) 120 	(C)				
3	Mathematics	MCQ	Number of sequences of ten terms (0, 1, or 2) containing exactly five 1s and exactly three 2s. 	(A) 360, (B) 45, (C) 2520, (D) 1820 	(C)				
4	Mathematics	MCQ	Given twice differentiable f:R→R and f′(0)=1/2, find the value of 24f′′(35π​). 	(A) 2, (B) -3, (C) 3, (D) -2 	(B)				
5	Mathematics	MCQ	Find the term independent of x in the expansion of ((x2/3+1−x1/3)(x+1)​−(x−x1/2)(x−1)​)10.	(A) 210, (B) 150, (C) 120, (D) 160 	(A)				
6	Mathematics	MCQ	Number of solutions for 22​cos2θ+(2−6​)cosθ−3​=0 for θ∈[−2π,2π]. 	(A) 12, (B) 6, (C) 8, (D) 10 	(C)				
7	Mathematics	MCQ	In an A.P. where ∑k=112​a2k−1​=−572​a1​, if ∑k=1n​ak​=0, find n. 	(A) 11, (B) 10, (C) 18, (D) 17 	(A)				
8	Mathematics	MCQ	Function f(x)=2x3−9ax2+12a2x+1 has max/min at p and q. If p2=q, find f(3). 	(A) 55, (B) 10, (C) 23, (D) 37 	(D)				
9	Mathematics	MCQ	If Pn​=αn+βn, P10​=123, P9​=76, P8​=47, and P1​=1, find the quadratic equation for 1/α,1/β. 	(A) x2−x+1=0, (B) x2+x−1=0, (C) x2−x−1=0, (D) x2+x+1=0 	(B)				
10	Mathematics	Numerical	Value of α3 if ∫0e3​[ex−11​]dx=α−loge​2.	N/A	8				
11	Mathematics	Numerical	Thrice differentiable odd function f(x). Find 9f(loge​3) if f′′(x)=f(x) and f′(0)=3.	N/A	36				
12	Chemistry	MCQ	Identify aromatic compounds from a given list (a-h).	(A) e, g aromatic; (D) a, c, d, e, h aromatic... 	(D)				
13	Chemistry	MCQ	Identify the IUPAC name of compound [E] formed from optically active alkyl halide C4​H9​Br.	(A) But-2-yne, (B) Butan-2-ol, (C) Butan-2-one... 	(C)				
14	Chemistry	MCQ	Which graph correctly represents KH​ at 1 bar for gases in water vs. temperature?	(A), (B), (C), (D) (Graphic options) 	(D)				
15	Chemistry	MCQ	Vapour pressure of solution (1 mol A + 3 mol B) is 500 mmHg. Pure A is 200 mmHg. Find pure B.	(A) 1400 mmHg, A; (D) 600 mmHg, A 	(D)				
16	Chemistry	MCQ	Mass of CaCl2​ formed from 250 mL of 0.76 M HCl reacting with 1000 g CaCO3​.	(A) 3.908 g, (B) 2.636 g, (C) 10.545 g, (D) 5.272 g 	(C)				
17	Chemistry	MCQ	Hybridization of molecule with non-zero dipole and highest lone pairs on central atom (SO2​,XeF2​, etc). 	(A) sp3, (B) dsp2, (C) sp3d2, (D) sp3d 	(D)				
18	Chemistry	Numerical	Number of electrons in the eg​ orbital of [M(CN)6​]4− where M is Mn, Cr, Co, or Fe. 	N/A	1				
19	Chemistry	Numerical	Weight of 0.1 mol of antiviral compound (P) in 10−1 g.	N/A	372				
20	Physics	MCQ	A light wave is propagating with plane wave fronts of the type $x+y+z=$ constant. The angle made by the direction of wave propagation with the x-axis is:	(1) $\cos^{-1}(\\frac{1}{\\sqrt{3}})$ (2) $\cos^{-1}(\\frac{2}{3})$ (3) $\cos^{-1}(\\frac{1}{3})$ (4) $\cos^{-1}(\\sqrt{\\frac{2}{3}})$	-1	N/A	Direction of propagation is perpendicular to wavefront and symmetric about axes. $\cos^2\\alpha + \cos^2\\beta + \cos^2\\gamma = 1$.	N/A	N/A
21	Physics	MCQ	The equation for real gas is given by $(P+\\frac{a}{V^{2}})(V-b)=RT$. The dimension of $ab^{-2}$ is equivalent to that of:	(1) Planck's constant (2) Compressibility (3) Strain (4) Energy density	-4	N/A	$[a] = [P][V^2] = ML^5T^{-2}$; $[b] = [V] = L^3$. $[ab^{-2}] = ML^{-1}T^{-2}$, which is Energy density.	N/A	N/A
22	Physics	MCQ	A cord is wound around a 10kg wheel (R=10cm). If a steady pull of 20N is applied, the angular velocity after the cord unwinds by 1m is:	(1) 20 rad/s (2) 30 rad/s (3) 10 rad/s (4) 0 rad/s	-1	N/A	$W_F = 20 \\times 1 = 20J = \\Delta KE = \\frac{1}{2}I\\omega^2$. $I = 0.1 kg \\cdot m^2$. $\\omega = 20 rad/sec$.		N/A
23	Physics	MCQ	A slanted object AB is placed by a convex lens ($f=20cm$). Angle made by image with principal axis is:	(1) -\\alpha/2 (2) -45^\\circ (3) +45^\\circ (4) \\alpha	-2	N/A	$v=60cm, m=2$. Longitudinal magnification $dv = m^2 du = 4$. $h_i = 4$. $\\tan\\theta = -4/4 \\Rightarrow -45^\\circ$.		[Image showing image A' formation]
24	Physics	MCQ	Force on charge +q placed midway between two parallel plates with surface charge densities +\\sigma and -2\\sigma:	(1) \\frac{\\sigma q}{4\\epsilon_0} (2) \\frac{3\\sigma q}{2\\epsilon_0} (3) \\frac{3\\sigma q}{4\\epsilon_0} (4) \\frac{\\sigma q}{2\\epsilon_0}	-2	N/A	$E_{net} = \\frac{\\sigma}{2\\epsilon_0} - (-\\frac{2\\sigma}{2\\epsilon_0}) = \\frac{3\\sigma}{2\\epsilon_0}$. $F = qE$.		N/A
25	Physics	MCQ	River flows at 9km/h. Boat speed is 27km/h. It crosses in 30s at $150^\\circ$ to flow. Width is:	(1) 300m (2) 112.5m (3) 75m (4) 112.5\\sqrt{3}m	-2	N/A	$V_\\perp = 27 \\times \\cos 60^\\circ = 13.5 km/hr$. $S = Vt = 13.5 \\times \\frac{5}{18} \\times 30 = 112.5m$.	N/A	[Vector diagram of boat velocity]
26	Physics	MCQ	Point charges +q at origin and +9q at (d,0,0). Point where electric field vanishes is:	(1) cite_start (2) (d/4,0,0) (3) (3d/4,0,0) (4) (d/3,0,0)	-2	N/A	$\\frac{kq}{x^2} = \\frac{k9q}{(d-x)^2} \\Rightarrow \\frac{d-x}{x} = 3 \\Rightarrow x = d/4$.	N/A	[Diagram of charges q and 9q]
27	Physics	MCQ	Mobile battery rated 4.2V, 5800 mAh. Energy stored when fully charged:	(1) 43.8 kJ (2) 48.7 kJ (3) 87.7 kJ (4) 24.4 kJ	-3	N/A	$Energy = V \\cdot q = 4.2 \\times 5800 \\times 10^{-3} \\times 3600 \\approx 87.7 kJ$.	N/A	N/A
28	Physics	MCQ	Resultant of $x_1=\\sqrt{7}\\sin 5t$ and $x_2=2\\sqrt{7}\\sin(5t+\\pi/3)$. Max acceleration is $x \\times 10^{-2} ms^{-2}$. $x=$:	(1) 175 (2) 25\\sqrt{7} (3) 5\\sqrt{7} (4) 125	-1	N/A	Resultant amplitude $A=7$. $a_{max} = A\\omega^2 = 7 \\times 25 = 175 cm/s^2$.	N/A	[Phasor diagram for SHM]
29	Physics	MCQ	Relationship between magnetic susceptibility ($\\chi$) and magnetic permeability ($\\mu$):	(1) \\chi=\\frac{\\mu}{\\mu_0}-1 (2) \\chi=\\frac{\\mu_r}{\\mu_0}+1 (3) \\chi=\\mu_r+1 (4) \\chi=1-\\frac{\\mu}{\\mu_0}	-1	N/A	$\\mu_r = 1 + \\chi$ and $\\mu_r = \\mu/\\mu_0$. Thus $\\chi = \\frac{\\mu}{\\mu_0} - 1$.	N/A	N/A
30	Physics	MCQ	Zener diode ($V_Z=5V, V_{in}=25V, R_s=400\\Omega$). Zener current is 4x load current. $I_L$ and $R_L$:	(1) 20mA, 250\\Omega (2) 10A, 0.5\\Omega (3) 0.02mA, 250\\Omega (4) 10mA, 500\\Omega	-4	N/A	$I_{total} = (25-5)/400 = 50mA$. $I_Z + I_L = 50mA; 4I_L + I_L = 50mA \\Rightarrow I_L = 10mA$. $R_L = 5/0.01 = 500\\Omega$.	N/A	[Zener regulator circuit]
31	Physics	MCQ	In an adiabatic process, which statement is true?	(1) Molar heat capacity infinite (2) W = \\Delta U (3) Molar heat capacity zero (4) U decreases as T increases	-3	N/A	For adiabatic, $dQ=0$, so Molar heat capacity $C = dQ/dT = 0$.	N/A	N/A
32	Physics	MCQ	Square lamina OABC (10cm) pivoted at O. If stationary, magnitude of F is:	(1) 20 N (2) 0 (3) 10 N (4) 10\\sqrt{2} N	-3	N/A	Torque about O must be zero. $\\tau_O = 10\\ell - F\\ell = 0 \\Rightarrow F = 10N$.	[Diagram of square lamina OABC with forces]	N/A
33	Physics	MCQ	$B_1$ at center of coil, $B_2$ at axial distance $x$. If $x:R=3:4$, $B_2/B_1$ is:	(1) 4:5 (2) 16:25 (3) 64:125 (4) 25:16	-3	N/A	$B_2/B_1 = \\sin^3\\theta$. Given $x:R=3:4$, $\\sin\\theta = R/\\sqrt{R^2+x^2} = 4/5$. Ratio = $(4/5)^3 = 64/125$.	N/A	[Diagram of circular coil with point P]
34	Physics	MCQ	Bohr model: Compare ground state H energy with $He^+$ (1st excited) and $Li^{++}$ (2nd excited).	(1) B, D only (2) A, B only (3) A, D only (4) A, C only	-2	N/A	$E \\propto Z^2/n^2$. H ($1^2/1^2=1$). $He^+$ excited ($2^2/2^2=1$). $Li^{++}$ excited ($3^2/3^2=1$). A and B are correct.	N/A	N/A
35	Physics	MCQ	Rod MOI is $\\alpha$. Cut in two and joined as a cross. New MOI about center is:	(1) \\alpha (2) \\alpha/4 (3) \\alpha/8 (4) \\alpha/2	-2	N/A	Original $\\alpha = ML^2/12$. New system is two rods of mass $M/2$ and length $L/2$. Total MOI = $2 \\times [(M/2)(L/2)^2/12] = ML^2/48 = \\alpha/4$.	N/A	[Diagram of rod and cross shape]
36	Physics	MCQ	Spherical surface separates $n_1=1$ and $n_2=1.5$ ($R=0.4m$). Distance of image of object O is:	(1) 0.24m right (2) 0.4m left (3) 0.24m left (4) 0.4m right	-2	N/A	$\\frac{1.5}{v} - \\frac{1}{-0.2} = \\frac{1.5-1}{0.4} \\Rightarrow v = -0.4m$ (left).		N/A
37	Physics	MCQ	Match List-I (Viscosity, Intensity, Pressure gradient, Compressibility) with List-II (Dimensions).	(1) A-I, B-IV... (2) A-IV, B-I, C-II, D-III (3) A-IV, B-II... (4) A-II, B-III...	-2	N/A	Viscosity: $ML^{-1}T^{-1}$. Intensity: $MT^{-3}$. Press. Grad: $ML^{-2}T^{-2}$. Comp: $M^{-1}LT^2$.	N/A	N/A
38	Physics	MCQ	Bob (100mg, +10\\mu C) on string (1m) near sheet at $45^\\circ$. Charge density \\sigma of sheet is:	(1) 0.885 nC/m^2 (2) 17.7 nC/m^2 (3) 885 nC/m^2 (4) 1.77 nC/m^2	-4	N/A	$q(\\frac{\\sigma}{2\\epsilon_0}) = mg \\tan 45^\\circ \\Rightarrow \\sigma = \\frac{2\\epsilon_0 mg}{q} = 1.77 nC/m^2$.		[Free body diagram of bob]
39	Physics	MCQ	Electron (KE from light) hits plate at A, curves in B-field, hits plate at B. Distance AB is:	(1) \\frac{\\sqrt{2m(\\frac{hc}{\\lambda}-\\phi)}}{eB} (3) \\frac{\\sqrt{8m(\\frac{hc}{\\lambda}-\\phi)}}{eB}	-3	N/A	$d_{AB} = 2R = 2\\frac{p}{eB} = \\frac{2\\sqrt{2m(KE)}}{eB} = \\frac{\\sqrt{8m(KE)}}{eB}$.	N/A	N/A
40	Physics	Numerical	Partitioned vessel. Window at 3m depth. Water one side, liquid ($1.5 \\times 10^3$) other. Force to keep door shut:	N/A	N/A	150	$F_{ext} = (\\rho_l - \\rho_w)ghA = (500) \\times 10 \\times 3 \\times (100 \\times 10^{-4}) = 150 N$.	N/A	[Diagram of door/hinge forces]
41	Physics	Numerical	Steel wire (2m, $Y=2\\times10^{11}$). Poisson ratio 0.2, trans. strain $10^{-3}$. Potential energy density is $\\__ \\times 10^5$:	N/A	N/A	25	Long. strain $\\epsilon = 10^{-3}/0.2 = 5 \\times 10^{-3}$. $u = \\frac{1}{2}Y\\epsilon^2 = 25 \\times 10^5 J/m^3$.	N/A	N/A
42	Physics	Numerical	Single slit diffraction (628 nm). Angular separation between 2nd left and 3rd right minima is $30^\\circ$. Slit width (\\mu m):	N/A	N/A	6	$\\theta = (2\\lambda/a) + (3\\lambda/a) = 5\\lambda/a$. $\\pi/6 = 5(628 \\times 10^{-9})/a \\Rightarrow a \\approx 6 \\mu m$.	N/A	[Diagram of angular separation]
43	Physics	Numerical	\\gamma_A (monoatomic), \\gamma_B (polyatomic, 3T+3R+1V modes). \\frac{\\gamma_A}{\\gamma_B} = (1+\\frac{1}{n}). n=:	N/A	N/A	3	$f_A=3, \\gamma_A=5/3$. $f_B=3+3+2(1)=8, \\gamma_B=10/8$. Ratio $40/30 = 1 + 1/3 \\Rightarrow n=3$.	N/A	N/A
44	Physics	Numerical	Travel $x$ at $v_1=5 m/s$, then $3x/2$ at $v_2$. Average velocity is $50/7 m/s$. $v_2=$:	N/A	N/A	10	$V_{avg} = \\frac{x + 1.5x}{(x/5) + (1.5x/v_2)}$. $50/7 = 2.5 / (0.2 + 1.5/v_2) \\Rightarrow v_2 = 10 m/s$.	N/A	N/A"""

import re

def parse_options(options_str):
    if not options_str or options_str == "N/A":
        return None
        
    options_str = options_str.strip()
    
    # Split using regex looking for delimiters (space/comma) followed by loopahead for option marker usually (A)-(D) or (1)-(4)
    # The pattern matches:
    # 1. Start of string (implied for first element) OR
    # 2. A separator: (comma optional, then whitespace)
    # Followed by a lookahead (?=...) ensuring the next characters are (X)
    
    # This split might produce an empty first element if the string starts with a delimiter, but typically it starts with "(1)..."
    # parts = re.split ensures the delimiters are consumed, but we use lookahead for the marker so the marker stays with the content.
    
    # Pattern: \s*(?:,?\s+)?(?=\([A-Da-d0-9]\))
    # Note: We specifically target [A-D] and [1-4] or digits generally to avoid false positives.
    # User examples show (1)-(4) and (A)-(D).
    
    parts = re.split(r'(?:,\s*|\s+)(?=\([A-D1-4]\))', options_str)
    
    # Clean up results
    cleaned = [p.strip() for p in parts if p.strip()]
    
    # Fallback: if split didn't result in >1 parts but it looks like it has multiple options (shouldn't happen with correct regex but safety net)
    if len(cleaned) <= 1 and ',' in options_str:
         # Try simpler comma split if strict regex failed? 
         # Likely the regex covers commas too. 
         pass
         
    return cleaned

questions = []
lines = data.split('\n')
# Skip header
lines = lines[1:]

for line in lines:
    if not line.strip(): continue
    parts = line.split('\t')
    if len(parts) < 10:
        continue # Skip malformed
        
    # Cols:
    # 0: Q No, 1: Subject, 2: Type, 3: Text, 4: Options, 5: Correct Opt
    # 6: Int Answer, 7: Sol Text, 8: Q Image, 9: Opt Image
    
    q_type = "MCQ" if parts[2].strip() == "MCQ" else "NUMERICAL"
    
    # Parsing Correct Option logic for Physics questions (rows 20+)
    # Example: "-1" from text.
    # Physics options are "(1) ... (2) ..."
    # Correct Option in table is "-1" or "-4". This usually means Option 1 or Option 4.
    # I should map this to "(1)" or "(4)" to match option strings.
    # Also for Math, correct option is "(B)".
    
    correct_opt_raw = parts[5].strip()
    correct_option = None
    if q_type == "MCQ":
        if correct_opt_raw.startswith("-"):
             # e.g. -1 -> (1)
             idx = correct_opt_raw.replace("-", "")
             correct_option = f"({idx})"
        else:
             correct_option = correct_opt_raw
    
    correct_ans = None
    if parts[6].strip() and parts[6].strip() != "N/A":
        try:
            correct_ans = float(parts[6].strip())
        except:
            pass
            
    q = {
        "subject": parts[1].strip(),
        "exam_name": "JEE",  # Defaulting to JEE
        "paper_date": "2024-01-27", # Defaulting date
        "type": q_type,
        "question_text": parts[3].strip(),
        "options": parse_options(parts[4].strip()) if q_type == "MCQ" else None,
        "correct_option": correct_option,
        "correct_answer": correct_ans,
        "solution_text": parts[7].strip() if parts[7].strip() != "N/A" else None,
        "question_image": parts[8].strip() if parts[8].strip() != "N/A" else None,
        "explanation_image": parts[9].strip() if len(parts) > 9 and parts[9].strip() != "N/A" else None
    }
    
    questions.append(q)

with open('questions_import.json', 'w', encoding='utf-8') as f:
    json.dump(questions, f, indent=2)

print(f"Parsed {len(questions)} questions.")
