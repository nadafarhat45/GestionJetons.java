import java.util.ArrayList;
import java.util.Collections;

class StockCentral {
    private ArrayList<String> produits = new ArrayList<>();

    // La synchronisation est cruciale ici pour éviter les erreurs sur l'ArrayList
    public synchronized void ajouterProduit(String nom) {
        produits.add(nom);
        System.out.println(Thread.currentThread().getName() + " a ajouté : " + nom);
    }

    public void afficherEtTrier() {
        Collections.sort(produits);
        System.out.println("\nInventaire final (" + produits.size() + " articles) :");
        for (String p : produits) {
            System.out.println("- " + p);
        }
    }
}

class Entrepot  extends Thread {
    // Ce thread ajoute au stock centrale les produits en arrivage 

    // 1. liste des attributs
    private String[] arrivage;
    private StockCentral stock;
// 2. le constructeur
public Entrepot (String nom, String[] arrivage, StockCentral stock) {
    super(nom);
    this.arrivage = arrivage;
    this.stock = stock;
}

// 3. la méthode run()
public void run() {
    for (String p : arrivage) {
        stock.ajouterProduit(p);
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) { e.printStackTrace(); }
    }
}
}

public class GestionMultiEntrepots {
public static void main(String[] args) throws InterruptedException {
    StockCentral stock = new StockCentral();

    String[] camiona = {"Laptop", "Clavier", "Souris"};
    String[] camionb = {"Ecran", "Casque", "Imprimante"};

//Préparer deux thread pour ajouter, au stock centrale stock, les produits en arrivage de deux camions.
    Entrepot e1 = new Entrepot ("Entrepôt-A", camiona, stock);
    Entrepot e2 = new Entrepot ("Entrepôt-B", camionb, stock);

//Lancer les deux thread
    e1.start();
    e2.start();

    // On attend la fin des livraisons avant d'afficher le bilan
    e1.join();
    e2.join();

    stock.afficherEtTrier();  //afficher l’état du stock centrale stock 
}
}

