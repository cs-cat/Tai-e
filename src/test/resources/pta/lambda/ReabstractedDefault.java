class ReabstractedDefault {

    interface Parent {
        default Object apply(Object x) {
            return fallback;
        }

        default Object apply(int i) {
            return overload;
        }
    }

    interface Child extends Parent {
        @Override
        Object apply(Object x);

        default Object forward(Object x) {
            return apply(x);
        }
    }

    interface Indirect extends Parent, Child {}

    interface Restored extends Child {
        @Override
        default Object apply(Object x) {
            return overload;
        }

        Object call(Object x);
    }

    interface Combined extends Parent, Restored {}

    static class Plain implements Parent {}

    static Object fallback = new Object();
    static Object overload = new Object();

    static Object identity(Object x) {
        return x;
    }

    public static void main(String[] args) {
        Object input = new Object();
        Child child = ReabstractedDefault::identity;
        Parent parent = child;
        Object direct = parent.apply(input);
        Object forwarded = child.forward(input);
        Indirect indirect = ReabstractedDefault::identity;
        Object inherited = indirect.apply(input);
        PTAAssert.reachable("<ReabstractedDefault: java.lang.Object identity(java.lang.Object)>");
        PTAAssert.notEmpty(input, fallback, overload);
        PTAAssert.equals(input, direct, forwarded, inherited);
        PTAAssert.equals(fallback, new Plain().apply(input));
        Combined combined = ReabstractedDefault::identity;
        PTAAssert.equals(overload, child.apply(0), combined.apply(input));
    }
}
