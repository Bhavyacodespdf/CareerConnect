# How to run the Day 1–2 domain demo (no Spring, no Ollama needed)

```bash
cd CareerConnectAI
javac -d target/classes $(find src -name "*.java")
java -cp target/classes com.careerconnect.DomainDemo
```

Expected: 14 PASS, 0 FAIL, covering T-02, T-03, T-04, T-05, T-06, T-07, T-08, T-10, T-11 at the domain level.

To render the diagrams: open the `.puml` files at https://www.plantuml.com/plantuml or in the diagrams.net / VS Code PlantUML extension, then export PNG as `lld-class-diagram.png`, `sequence-apply.png`, `sequence-chat.png` for the deliverable structure.
