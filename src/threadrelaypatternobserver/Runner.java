/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package threadrelaypatternobserver;

/**
 *
 * @author Diego
 */
import java.util.*;
import javax.swing.*;

public class Runner implements Subject,Runnable {
     private final List<Observer> observers = new ArrayList<>();
    // Attributi
    private int pos;
    private int progresso;
    private double velocita;
    private boolean inPausa;
    private JProgressBar barra;
    

    public Runner(JProgressBar barra, double velocita, int pos) {
        this.pos = pos;
        this.progresso = 0;
        this.velocita = velocita;
        this.inPausa = false;
        this.barra = barra;
    }
    
     @Override
    public synchronized void addObserver(Observer o) {
        if (!observers.contains(o)) {
            observers.add(o);
        }
    }

    @Override
    public synchronized void removeObserver(Observer o) {
        observers.remove(o);
    }

    @Override
    public synchronized void notifyObservers() {
        List<Observer> copia = new ArrayList<>(observers);
        for (Observer o : copia) {
            o.update(progresso);
        }
    }
    
    public void riprendi() {
        synchronized (RelayRunForm.class) {
            inPausa = false;
            RelayRunForm.class.notifyAll();
        }
    }
    
    @Override
    public void run() {
        Random r = new Random();
        while (progresso < 100) {
            
            synchronized (RelayRunForm.class) {
                while (inPausa || pos > RelayRunForm.posAttuale) {
                    try {
                        RelayRunForm.class.wait();
                    } catch (InterruptedException ex) {
                        System.getLogger(Runner.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    }
                }
            }
            
            // Calcolo del nuovo progresso
            int incremento;
            if (pos > 0 && progresso < 10)
                incremento = (int) (r.nextInt(2) * velocita);
            else
                incremento = (int) (r.nextInt(4) * velocita);
            int nuovoProgresso = Math.min(progresso + incremento, 100);
            
            // Passaggio del testimone
            if (pos == RelayRunForm.posAttuale) {
                synchronized (RelayRunForm.class) {
                    if (nuovoProgresso >= 90) {
                        RelayRunForm.posAttuale++;
                        RelayRunForm.class.notifyAll();
                    }
                }
            }
            
            // Aggiorna lo stato e notifica gli Observer
            setProgresso(nuovoProgresso);
            
            try {
                Thread.sleep(100);
            } catch (InterruptedException ex) {
                System.getLogger(Runner.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        }
    }

    public int getProgresso() {
        return progresso;
    }

    public void setProgresso(int progresso) {
        this.progresso = progresso;
        notifyObservers();
    }

    public boolean isInPausa() {
        return inPausa;
    }

    public void setInPausa(boolean inPausa) {
        this.inPausa = inPausa;
    }

    public JProgressBar getBarra() {
        return barra;
    }

    public void setBarra(JProgressBar barra) {
        this.barra = barra;
    }
}