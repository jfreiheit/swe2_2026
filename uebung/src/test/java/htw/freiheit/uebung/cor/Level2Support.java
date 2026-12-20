package htw.freiheit.uebung.cor;

public class Level2Support extends SupportHandler {

    @Override
    protected boolean kannBearbeiten(int grad) {
        return grad == 2;
    }

    @Override
    protected String loeseProblem(String problem) {
        System.out.println("Level2Support hat gelöst: " + problem);
        return getClass().getSimpleName();
    }
}
