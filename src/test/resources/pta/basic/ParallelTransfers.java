class ParallelTransfers {

    static class A {}

    static class B {}

    public static void main(String[] args) {
        Object x = args.length == 0 ? new A() : new B();
        // Both casts flow from x to y, but accept different objects.
        Object y = args.length == 0 ? (A) x : (B) x;
        PTAAssert.sizeEquals(2, y);

        // The recursive return and the cast share the same endpoints.
        Object z = relay(args.length, x);
        PTAAssert.sizeEquals(2, z);
    }

    static Object relay(int n, Object x) {
        if (n < 0) {
            return x;
        }
        Object result = n == 0 ? (A) x : relay(-1, x);
        PTAAssert.sizeEquals(2, result);
        return result;
    }
}
