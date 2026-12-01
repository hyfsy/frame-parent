
package io.github.hyfsy.frame.examples.service.mq;

public class Payload {

    public static class Msg1 extends AbstractMsg {
        public Msg1() {} // for deserializer

        public Msg1(int id, String name) {
            super(id, name);
        }
    }

    public static class Msg2 extends AbstractMsg {
        public Msg2() {}

        public Msg2(int id, String name) {
            super(id, name);
        }
    }

    public static class Msg3 extends AbstractMsg {
        public Msg3() {}

        public Msg3(int id, String name) {
            super(id, name);
        }
    }

    public static class Msg4 extends AbstractMsg {
        public Msg4() {}

        public Msg4(int id, String name) {
            super(id, name);
        }
    }

    public static class Msg5 extends AbstractMsg {
        public Msg5() {}

        public Msg5(int id, String name) {
            super(id, name);
        }
    }

    public static class Msg6 extends AbstractMsg {
        public Msg6() {}

        public Msg6(int id, String name) {
            super(id, name);
        }
    }

    public static class Msg7 extends AbstractMsg {
        public Msg7() {}

        public Msg7(int id, String name) {
            super(id, name);
        }
    }

    public static class Msg8 extends AbstractMsg {
        public Msg8() {}

        public Msg8(int id, String name) {
            super(id, name);
        }
    }

    public static class Msg9 extends AbstractMsg {
        public Msg9() {}

        public Msg9(int id, String name) {
            super(id, name);
        }
    }

    public static class Msg10 extends AbstractMsg {
        public Msg10() {}

        public Msg10(int id, String name) {
            super(id, name);
        }
    }

    public static class Msg11 extends AbstractMsg {
        public Msg11() {}

        public Msg11(int id, String name) {
            super(id, name);
        }
    }

    public static class Msg12 extends AbstractMsg {
        public Msg12() {}

        public Msg12(int id, String name) {
            super(id, name);
        }
    }

    public static class Msg13 extends AbstractMsg {
        public Msg13() {}

        public Msg13(int id, String name) {
            super(id, name);
        }
    }

    public static class Msg14 extends AbstractMsg {
        public Msg14() {}

        public Msg14(int id, String name) {
            super(id, name);
        }
    }

    public static class Msg15 extends AbstractMsg {
        public Msg15() {}

        public Msg15(int id, String name) {
            super(id, name);
        }
    }

    public static abstract class AbstractMsg {

        private String kls = getClass().getName();
        private int id;
        private String name;

        public AbstractMsg() {}

        public AbstractMsg(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public String getKls() {
            return kls;
        }

        public void setKls(String kls) {
            this.kls = kls;
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
