# 🌌 Galaxy Trucker - Progetto Finale di Ingegneria del Software (AA 2024-2025)

![Gioco](JavaProject/src/main/resources/Images/start_screen.PNG)

Implementazione del gioco da tavolo **Galaxy Trucker** come progetto di Ingegneria del Software. Il progetto consiste nell’implementazione di un sistema client-server in grado di gestire **più partite simultaneamente**, ciascuna composta da **2 a 4 giocatori**. Ogni giocatore può scegliere se giocare tramite interfaccia **Testutale (TUI)** o **grafica (GUI)**.

Il progetto segue il design pattern **MVC (Model-View-Controller)** ed è dotato di una rete personalizzata. Maggiori dettagli architetturali sono descritti nei diagrammi e nella documentazione.

---
### Componenti del Gruppo

- [David Gadiaga](https://github.com/DavidGadiaga)
- [Nicolas Grasselli](https://github.com/nicolasgrasselli)
- [Anita Grossi](https://github.com/anitagrossi)
- [Rocco Nazzarelli](https://github.com/RoccoNazzarelliPolimi)


---

## 📚 Documentazione

### UML
Di seguito vengono riportati alcuni dei diagrammi uml più significativi
 - [UML INIZIALI](deliverables/final/UML/UML%20INIZIALI)
 - [UML FINALI](deliverables/final/UML/UML%20FINALI)



### JavaDoc
La maggior parte delle classi e dei metodi sono stati commentati e descritti seguendo lo standard Java con JavaDoc. La documentazione è disponibile su report JavaDoc.


### 📊 Line Coverage Report
I test unitari presenti nella directory `test/` coprono:
- ✅ 89% del **Model**
- ✅ 44% della copertura complessiva del codice

---

## 🧰 Strumenti Utilizzati

| Libreria / Tool | Descrizione |
|-----------------|-------------|
| **Maven**       | Build automation tool |
| **JavaFX**      | Libreria grafica per la GUI |
| **JUnit**       | Framework di testing |
| **Draw.io**    | Generatore di diagrammi UML |
| **sequencediagram.org** | Generatore di diagrammi UML |
---

## ✨ Funzionalità

### Funzionalità implementate
- ✔️ Regole complete del gioco Galaxy Trucker
- ✔️ Interfaccia CLI
- ✔️ Interfaccia GUI
- ✔️ Comunicazione via Socket e RMI

### 🧠 Funzionalità Avanzate (2FA)
- 💬 **Volo di prova**:  avviodel gioco con regole diversificate
- ♻️ **Partite multiple**: il server può gestire **più partite simultaneamente**

---

## 🚀 Come Eseguire il Progetto

### 🧑‍💻 Client
