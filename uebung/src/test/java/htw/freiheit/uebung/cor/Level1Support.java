package htw.freiheit.uebung.cor;

public class Level1Support extends SupportHandler {

    @Override
    protected boolean kannBearbeiten(int grad) {
        return grad == 1;
    }

    @Override
    protected String loeseProblem(String problem) {
        System.out.println("Level1Support hat gelöst: " + problem);
        return getClass().getSimpleName();
    }
}
