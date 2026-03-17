    package games;

    import java.util.ArrayList;

    import edu.rutgers.cs112.BST.BSTNode;

    /**
     * This class contains methods to represent a Coliseum in Gladiators.
     * It manages cities, people, and the duel process.
     * 
     * @author Daniel Park
     */
    public class Coliseum {

        private ArrayList<City> cities; // all cities in Gladiators.
        private BSTNode<City> game; // root of the BST. The BST contains cities that are still in the game. 

        /**
         * Default constructor, initializes an empty list of cities.
         */
        public Coliseum() {
            cities = new ArrayList<>();
            game = null; 
        }

        /**
         * Sets up Gladiators, the universe in which the duels takes place.
         * Reads cities and people from the input file.
         * 
         * @param filename will be provided by client to read from using StdIn
         */
        public void setupGladiators(String filename) {
            StdIn.setFile(filename); // open the file - done only once here
            setupCities();
            setupPeople();
        }

        /**
         * Reads the following from input file:
         * - Number of cities
         * - city IDs
         * Add cities into the cities ArrayList in order of appearance. 
         */
        public void setupCities() {
            // WRITE YOUR CODE HERE 
    int numCities = StdIn.readInt();
        for (int i = 0; i < numCities; i++) {
            int cityId = StdIn.readInt();
            City newCity = new City(cityId);
            cities.add(newCity);
        }
    }
        
        /**
         * Reads the following from input file:
         * Number of people
         * Space-separated: first name, last name, birth month (1-12), age, city id, effectiveness 
         * 
         * You should add each person to the corresponding city based on their city id.
         * If the person's birth month is odd, add to oddPopulation, else add to evenPopulation.
         */
        public void setupPeople() { 
            // WRITE YOUR CODE HERE
        int numPeople = StdIn.readInt();

        for (int i = 0; i < numPeople; i++) {
            String firstName = StdIn.readString();
            String lastName = StdIn.readString();
            int birthMonth = StdIn.readInt();
            int age = StdIn.readInt();
            int cityId = StdIn.readInt();
            int effectiveness = StdIn.readInt();

            Person p = new Person(firstName, lastName, birthMonth, age, cityId, effectiveness);

            // Find the correct city
            for (City c : cities) {
                if (c.getCityNumber() == cityId) {
                    if (birthMonth % 2 == 0)
                        c.getEvenPopulation().add(p);
                    else
                        c.getOddPopulation().add(p);
                    break;
                }
            }

            // goes through each city in the array list and matches the city with the city id of the person. once the city id matches, it adds it to the even population or the odd population 
            // based on whether the cityID was even or odd. 
        }
        }
        

        /**
         * Adds a city to the game BST.
         * If the city is already added, do nothing
         *  
         * @param newCity the city we wish to add
         */
        public void addCityToGame(City newCity) {
            // WRITE YOUR CODE HERE
    if (newCity == null) return;

        if (game == null) {
            game = new BSTNode<>(newCity);
            return;
        }

        BSTNode<City> current = game;
        while (true) {
            int id = newCity.getCityNumber();
            int currId = current.getData().getCityNumber();

            if (id < currId) {
                if (current.getLeft() == null) {
                    current.setLeft(new BSTNode<>(newCity));
                    return;
                } else {
                    current = current.getLeft();
                }
            } else if (id > currId) {
                if (current.getRight() == null) {
                    current.setRight(new BSTNode<>(newCity));
                    return;
                } else {
                    current = current.getRight();
                }
            } else {
                // duplicate ID — do nothing
                return;
            }
        }
        }

    public City findCity(int id) {
        BSTNode<City> current = game;

        while (current != null) {
            int currentId = current.getData().getCityNumber();

            if (id == currentId) {
                return current.getData();  // found
            } else if (id < currentId) {
                current = current.getLeft();
            } else {
                current = current.getRight();
            }
        }

        return null; // not found
    }
    
        /**
         * Selects two duelers from the tree, according to a series of selection rules.
         * View the assignment description for exact implementation details.
         * 
         * @return the pair of dueler retrieved from this method.
         */
        public DuelPair selectDuelers() {
            DuelPair pair = new DuelPair();

        // 1. Try to find a young odd warrior
        findYoungOdd(game, pair);

        // 2. Try to find a young even warrior
        findYoungEven(game, pair);

        // 3. If no young odd warrior found, find random odd dueler
        findRandomOdd(game, pair);

        // 4. If no young even warrior found, find random even dueler
        findRandomEven(game, pair);

        return pair;
    }

    /* ---------------- Helper Methods ---------------- */

    /**
     * Preorder traversal to find a young odd warrior (Person1)
     */
    private void findYoungOdd(BSTNode<City> node, DuelPair pair) {
        if (node == null || pair.getPerson1() != null) 
        return;

        City city = node.getData();
        ArrayList<Person> oddPop = city.getOddPopulation();

        for (int i = 0; i < oddPop.size(); i++) {
            Person p = oddPop.get(i);
            if (p.isYoungWarrior()) {
                pair.setPerson1(p);
                oddPop.remove(i);
                return;
            }
        }   

        findYoungOdd(node.getLeft(), pair);
        findYoungOdd(node.getRight(), pair);
    }

    /**
     * Preorder traversal to find a young even warrior (Person2)
     */
    private void findYoungEven(BSTNode<City> node, DuelPair pair) {
        if (node == null || pair.getPerson2() != null)
        return;

        City city = node.getData();
        ArrayList<Person> evenPop = city.getEvenPopulation();

        for (int i = 0; i < evenPop.size(); i++) {
            Person p = evenPop.get(i);
            if (p.isYoungWarrior() &&
            (pair.getPerson1() == null || p.getCityNumber() != pair.getPerson1().getCityNumber())) {
                pair.setPerson2(p);
                evenPop.remove(i);
                return;
            }
        }

        findYoungEven(node.getLeft(), pair);
        findYoungEven(node.getRight(), pair);
    }

    /**
     * Preorder traversal to find a random odd dueler if none found yet
     */
    private void findRandomOdd(BSTNode<City> node, DuelPair pair) {
        if (node == null || pair.getPerson1() != null) return;

        City city = node.getData();
        ArrayList<Person> oddPop = city.getOddPopulation();

        if (!oddPop.isEmpty() &&
            (pair.getPerson2() == null || city.getCityNumber() != pair.getPerson2().getCityNumber())) {

            int index = StdRandom.uniform(oddPop.size());
            Person p = oddPop.remove(index);
            pair.setPerson1(p);
            return;
        }

        findRandomOdd(node.getLeft(), pair);
        findRandomOdd(node.getRight(), pair);
    }

    /**
     * Preorder traversal to find a random even dueler if none found yet
     */
    private void findRandomEven(BSTNode<City> node, DuelPair pair) {
        if (node == null || pair.getPerson2() != null) return;

        City city = node.getData();
        ArrayList<Person> evenPop = city.getEvenPopulation();

        if (!evenPop.isEmpty() &&
            (pair.getPerson1() == null || city.getCityNumber() != pair.getPerson1().getCityNumber())) {

            int index = StdRandom.uniform(evenPop.size());
            Person p = evenPop.remove(index);
            pair.setPerson2(p);
            return;
        }

        findRandomEven(node.getLeft(), pair);
        findRandomEven(node.getRight(), pair);
        }

        /**
         * Removes a city from the BST given the city id.
         * 
         * @param id the city to eliminate
         */
    public void eliminateCity(int id) {
        game = eliminateCityHelper(game, id);
    }

    private BSTNode<City> eliminateCityHelper(BSTNode<City> node, int id) {
        if (node == null) return null;

        int currId = node.getData().getCityNumber();
        System.out.println("Visiting City " + currId + ", looking for " + id);
        if (id < currId) {
            node.setLeft(eliminateCityHelper(node.getLeft(), id));
        } else if (id > currId) {
            node.setRight(eliminateCityHelper(node.getRight(), id));
        } else {
            // ---- City found ----
            if (node.getLeft() == null) return node.getRight();   // 0 or 1 child
            if (node.getRight() == null) return node.getLeft();   // 0 or 1 child

            // Case 3: two children → find inorder successor (smallest in right)
            BSTNode<City> successor = findMin(node.getRight());
            City successorCity = successor.getData();

            // Keep existing left, delete successor from right
            BSTNode<City> rightSubtree = eliminateCityHelper(node.getRight(), successorCity.getCityNumber());

            // Build a fresh node with the successor's data, reattach subtrees
            BSTNode<City> newNode = new BSTNode<>(successorCity);
            newNode.setLeft(node.getLeft());
            newNode.setRight(rightSubtree);
            return newNode;
        }

        return node;
    }

    /** finds the smallest (leftmost) node in a subtree */
    private BSTNode<City> findMin(BSTNode<City> node) {
        while (node.getLeft() != null) node = node.getLeft();
        return node;
    }

        /**
         * Eliminates a dueler from a pair of duelers.
         * - Both duelers in the DuelPair argument given will duel
         * - Winner gets added back to their city
         * - If a cities odd OR even population is empty, eliminate it from the game 
         * 
         * @param pair of persons to fight each other.
         */
    public void eliminateDueler(DuelPair pair) {
        if (pair == null) return;

        Person odd = pair.getPerson1();   // odd dueler
        Person even = pair.getPerson2();  // even dueler

        if (odd == null && even == null) {
            return;   // nothing to return
        }

        if (odd != null && even == null) {
            City city = findCity(odd.getCityNumber());
            if (city != null) {
                city.getOddPopulation().add(odd);
            }
            return;  
        }

        if (even != null && odd == null) {
            City city = findCity(even.getCityNumber());
            if (city != null) {
                city.getEvenPopulation().add(even);
            }
            return;   
        }

        Person winner = odd.duel(even);
        Person loser;

    
        if (winner == odd) {
            loser = even;
        } else {
            loser = odd;
        }

        City winnerCity = findCity(winner.getCityNumber());
        if (winnerCity != null) {
            int birthMonth = winner.getBirthMonth();
            if (birthMonth % 2 == 0) {
                winnerCity.getEvenPopulation().add(winner);
            } else {
                winnerCity.getOddPopulation().add(winner);
            }
        }

        City loserCity = findCity(loser.getCityNumber());

        if (winnerCity != null) {
            if (winnerCity.getOddPopulation().size() == 0 ||
                winnerCity.getEvenPopulation().size() == 0) {
                eliminateCity(winnerCity.getCityNumber());
            }
        }


        if (loserCity != null) {
            if (loserCity.getOddPopulation().size() == 0 ||
                loserCity.getEvenPopulation().size() == 0) {
                eliminateCity(loserCity.getCityNumber());
            }
        }
    }

        /**
         * ***** DO NOT REMOVE OR UPDATE this method *********
         * 
         * Obtains the list of cities for the Driver.
         * 
         * @return the ArrayList of cities for selection
         */
        public ArrayList<City> getCities() {
            return this.cities;
        }

        /**
         * ***** DO NOT REMOVE OR UPDATE this method *********
         * 
         * Returns the root of the BST
         */
        public BSTNode<City> getRoot() {
            return game;
        }
    }