//La classe Reserve
class Reserve {
    private int jetons = 0,  cumuleAjout = 0;
    public Reserve(){ jetons  =0 ;}
    public synchronized void ajouter() {
        jetons ++;cumuleAjout++;
        System.out.println("JETON AJOUTÉ. Total : " + jetons );
        notifyAll(); // Réveille le consommateur qui attend
    }

    public synchronized void retirer() throws InterruptedException {
        while (jetons == 0) {
            System.out.println("RESERVE VIDE. Attente d'un jeton...");
            wait(); // Attend qu'un jeton soit ajouté
        }
        jetons  --;
        System.out.println("JETON RETIRÉ. Total : " + jetons );
    }

    public synchronized int getQuantite() {
        return jetons ;
    }
    public synchronized int getCumuleAjout() {
        return cumuleAjout ;
    }
}

//Les classes de Threads : Producteur et Consommateur

class Producteur extends Thread {
    // 1. liste des attributs
    	private Reserve R;

    // 2. le constructeur
    	public Producteur(Reserve R) { this.R = R; }

    // 3. la méthode run()
    public void run() {
        for (int i = 0; i < 10; i++) {
            R.ajouter();
            try { Thread.sleep(500); } catch (InterruptedException e) {}
        }
    }
}

class Consommateur extends Thread {
    // 1. liste des attributs
    private Reserve R;

    // 2. le constructeur
    public Consommateur(Reserve R) { this.R = R; }

    // 3. la méthode run()
    public void run() {
        for (int i = 0; i < 10; i++) {
            try {
                R.retirer();
                Thread.sleep(700); // Consomme un peu plus lentement
            } catch (InterruptedException e) {}
        }
    }
}

//Classe Principale
public class test {
    public static void main(String[] args) {
        Reserve reserve = new Reserve();

        Producteur 	p = new Producteur(reserve);
        Consommateur 	c = new Consommateur(reserve);


        // Thread Superviseur
        Thread superviseur = new Thread( () -> {
            for (int i = 0; i < 5; i++) {
                try {
                    Thread.sleep(1000);
                    int qt = reserve.getQuantite() ;
                    int cumuleaj = reserve.getCumuleAjout();
                    System.out.println("[SUPERVISEUR] État réserve : " + qt + "  CUMULE AJ = " + cumuleaj);
                    System.out.println();

                } catch (InterruptedException e) {}
            }
        });

        p.start();
        c.start();
        superviseur.start();
    }
}
