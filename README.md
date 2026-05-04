# **CS 1501 — Assignment 5: PittNet Shield** 🔐🛡️

> ⚙️ *Note:* This assignment was developed with the help of **OpenAI ChatGPT** to brainstorm and generate parts of the scaffolding and documentation files to speed up prototyping.

## **Overview**

In this assignment, you will analyze the resilience of a simplified computer network **PittNet** under a targeted cyber attack. You are given an undirected, weighted graph representing machines (nodes) and network links (edges).

Your goal is to model how an attacker would **propagate** through the network at a minimum probability of detection

This assignment is **command‑line based**, similar to Assignments 3 and 4.

---

## **Attacker Propagation Tree (MST Based on Detection Probability)**

The attacker wants to compromise *all* machines while minimizing the likelihood of detection. This is modeled by computing a **Minimum Spanning Tree (MST)** of the PittNet graph as follows.

### **Interpreting Edge Weights (Probability of Detection → MST Weight)**

Each edge in the graph file includes a **probability of detection** value `p` (e.g., `0.12` = 12%). From the attacker’s perspective, the goal is to choose the propagation tree that **minimizes the overall probability of being detected while spreading through the network**.

Each edge has a detection probability `p`, but MST algorithms require **additive weights**, whereas probabilities combine **multiplicatively**. Therefore, we need to reason carefully about how to convert each probability `p` into an MST-compatible weight `w`. Remember:

* MST algorithms minimize the **sum** of edge weights.
* Detection probabilities do **not** add when chaining edges.
* You must therefore define a weight function `w(p)` such that minimizing the sum of `w(p)` corresponds to **minimizing the overall probability of detection**.

To model a *stealthy attacker*, we want to **maximize** the probability of _not_ being detected:

```
Maximize: P(not detected) = product(1 - p_i)
```

This is equivalent to maximizing the sum of the logarithms:

```
Maximize: sum(ln(1 - p_i))
```
This is again equivalent to **minimizing** the negative of the sum.

```
Minimize: sum(-ln(1 - p_i))
```

To turn this into an MST-friendly additive metric, we define the weight of each edge `i` as:

```
w_i = -ln(1 - p_i)
```

### **Output Format**

Your program must print a single value, the **minimum overall probability of detection** for the attacker **as a percentage**, formatted to **two decimal places**:

```
XX.XX%
```

Note that:

```
P(detection) = 1 - P(not detected) = 1 - product(1 - p_i) = 1 - exp(-sum(w_i))
```

### **Edge Cases**

* **Graph disconnected:** print

  ```
  DISCONNECTED
  ```
* **The graph contains one node:** print `0`

### **Example Input Graphs and MST Detection Calculations**

Below are sample graphs showing how detection probabilities are interpreted and how the MST detection percentage is computed.

#### **Example 1 — Small Graph**

```
3
A
B
C
A B 0.10
A C 0.30
B C 0.20
```

Interpretation:

* The graph has three nodes: `A, B, C`.
* Each line `u v p c` gives an undirected edge with detection probability `p`.

### **Step 1 — Compute weights w = -ln(1 − p)**

| Edge | p    | 1 − p | w = -ln(1 − p)          |
| ---- | ---- | ----- | ---------------------- |
| A–B  | 0.10 | 0.90  | -ln(0.90)  ≈ 0.1053605 |
| A–C  | 0.30 | 0.70  | -ln(0.70)  ≈ 0.3566749 |
| B–C  | 0.20 | 0.80  | -ln(0.80)  ≈ 0.2231436 |

### **Step 2 — Sort by weight (Smallest = stealthiest)**

1. A–B   (0.1053605)
2. B–C   (0.2231436)
3. A–C   (0.3566749)

### **Step 3 — Run MST (e.g., Kruskal's)**

Pick edges 1 and 2:

* A–B
* B–C

### **Step 4 — Compute overall probability of NOT being detected**

Because:

```
w_total = sum(w_i)
```

Then:

```
product(1 − p_i) = exp(-w_total)
```

Compute:

```
w_total = -ln(0.90) + -ln(0.80) ≈ 0.3285041
product(1 − p_i) = exp(−0.3285041) ≈ 0.719999976219866
```

### **Step 5 — Convert to detection probability**

```
P(detected) = 1 − product(1 − p_i) = 1 - 0.719999976219866 = 0.280000023780134 = 28.00%
```

### **Final Output:**

```
28.00%
```

This example shows how the **logarithmic transformation** allows MST to correctly model the probability of detection across multiple edges.

---

### **Example 2 — Graph That Is Not Fully Connected**

```
5
A
B
C
D
E
A B 0.20
B C 0.10
D E 0.50
```

The node sets {A, B, C} and {D, E} are disconnected.

For example, if the attacker starts at `A`, the algorithm cannot reach `D` or `E`.

**Output:**

```
DISCONNECTED
```

---

## **Command‑Line Usage**

Your program must support the following command-line format:

```
java PittNetShield graph.txt
```

* `graph.txt` — input graph file

---

## **Implementation Notes**

* You may use **Prim’s** or **Kruskal’s** for MST.
* Input parsing and edge‑case handling will be tested.

---

## **What You Should Submit**

* Your `PittNetShield.java` file

---

## 📊 Grading Rubric

| Item                                | Points |
| ----------------------------------- | :----: |
| ✅ Autograder Tests                  |   100   |

### 💡 Grading Guidelines

* No partial credit will be given manually.

---

## **Good luck, and stay secure!** 🛡️
