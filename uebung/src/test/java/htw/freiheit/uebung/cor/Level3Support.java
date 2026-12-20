package htw.freiheit.uebung.cor;

public class Level3Support extends SupportHandler {

    @Override
    protected boolean kannBearbeiten(int grad) {
        return grad == 3;
    }

    @Override
    protected String loeseProblem(String problem) {
        System.out.println("Level3Support hat gelöst: " + problem);
        return getClass().getSimpleName();
    }
}
