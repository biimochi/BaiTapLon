import java.util.Random;

public class ACO_TSP_Solver {
    private double[][] distances;
    private double[][] pheromone;
    private int nCities;

    private int nAnts;
    private int nIteractions;
    private double a; //Muc do uu tien cua pheromone
    private double b; //Muc do uu tien cua 1/distances
    private double evaporation; //He so boc hoi
    private double Q; //Luong pheromone ma kien de lai

    private double minPheromone = 0.0000001;
    private Random random;
    private int bestTour[];
    private double bestLength = Double.POSITIVE_INFINITY;
    private double[] bestHistory;
    private boolean verbose = false;

    public ACO_TSP_Solver(double[][] distances,int nAnts, int nIteractions, double a, double b, double evaporation, double Q){
        this.distances = distances;
        this.nCities = distances.length;
        this.nAnts = nAnts;
        this.nIteractions = nIteractions;
        this.bestHistory = new double[nIteractions];
        this.a = a;
        this.b = b;
        this.evaporation = evaporation;
        this.Q = Q;
        this.random = new Random();
        this.pheromone = new double[nCities][nCities];

        initPheromone();
    }

    private void initPheromone(){
        double initial = 1;
        for (int i = 0; i < nCities; i++){
            for (int j = 0; j < nCities; j++){
                if (i != j){
                    pheromone[i][j] = initial;
                }
                else{
                    pheromone[i][j] = 0;
                }
            }
        }
    }

    //Ham chinh chay ACO
    public int[] solve(){
        Ants[] ants = new Ants[nAnts];
        for (int k = 0; k < nAnts; k++){
            ants[k] = new Ants(nCities);
        }

        for(int c = 0; c < nIteractions; c++){
            //Cho moi con kien xay dung 1 tour
            for (int k = 0; k < nAnts; k++){
                int startCity = random.nextInt(nCities);
                ants[k].reset(startCity);
                ants[k].buildTour(pheromone, distances, a, b, random);
                double length = ants[k].calculateTourLength(distances);

                if (length < bestLength){
                    bestLength = length;
                    bestTour = ants[k].tour.clone();
                }
            }

            //Boc hoi pheromone
            evaporatedPheromone();

            //Cap nhat pheromone
            for(int k = 0; k < nAnts; k++){
                depositPheromone(ants[k]);
            }

            if (verbose) {
                if ((c + 1) % 10 == 0 || c == nIteractions - 1) {
                    System.out.println("Iteration " + (c + 1) + " - Best length: " + bestLength);
                }
            }
            bestHistory[c] = bestLength;
        }
        return bestTour;
    }

    private void evaporatedPheromone() {
        for (int i = 0; i < nCities; i++) {
            for (int j = 0; j < nCities; j++) {
                pheromone[i][j] *= (1 - evaporation);
                if(i != j && pheromone[i][j] < minPheromone){
                    pheromone[i][j] = minPheromone;
                }
            }
        }
    }

    private void depositPheromone(Ants ants){
        double contribution = Q / ants.tourLength;
        int[] tour = ants.tour;
        int n = tour.length;

        for(int step = 0; step < n - 1; step ++){
            int from = tour[step];
            int to = tour[step + 1];
            pheromone[from][to] += contribution;
            pheromone[to][from] += contribution;
        }

        int last = tour[n - 1];
        int first = tour[0];
        pheromone[last][first] += contribution;
        pheromone[first][last] += contribution;
    }

    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
    }

    public int[] getBestTour() {
        return bestTour == null ? null : bestTour.clone();
    }

    public double getBestLength() {
        return bestLength;
    }

    public double[] getBestHistory() {
        return bestHistory;
    }

}
