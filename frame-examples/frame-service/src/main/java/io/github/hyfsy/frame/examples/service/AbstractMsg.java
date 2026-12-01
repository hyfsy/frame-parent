
package io.github.hyfsy.frame.examples.service;

public abstract class AbstractMsg {

    private String kls = getClass().getName();
    private int id;
    private String name;

    public AbstractMsg() {
    }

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
