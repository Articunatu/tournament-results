package tr_server.tr_server.tr_domain;

public enum TournamentType {
    MAJOR {
        @Override
        public int getPointsForPlacement(int placement) {
            return switch (placement) {
                case 1 -> 1000;
                case 2 -> 600;
                case 3 -> 430;
                case 4 -> 290;
                case 5 -> 215;
                case 7 -> 145;
                case 9 -> 90; 
                case 13 -> 60; 
                case 17 -> 45; 
                case 24 -> 30; 
                case 33 -> 20; 
                case 49 -> 10; 
                default -> 0;
            };
        }
    },
    PREMIER {
        @Override
        public int getPointsForPlacement(int placement) {
            return switch (placement) {
                case 1 -> 2000;
                case 2 -> 1200;
                case 3 -> 860;
                case 4 -> 580;
                case 5 -> 430;
                case 7 -> 290;
                case 9 -> 215;
                case 13 -> 145;
                case 17 -> 90;
                case 24 -> 60; 
                case 33 -> 45; 
                case 49 -> 30; 
                case 65 -> 20; 
                case 98 -> 10; 
                default -> 0;
            };
        }
    },
    MINI {
        @Override
        public int getPointsForPlacement(int placement) {
            // Mini events use the source points recorded in the ranking workbook.
            return 0;
        }
    };

    public abstract int getPointsForPlacement(int placement);
}
