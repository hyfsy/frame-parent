
package io.github.hyfsy.frame.message.transaction.table;

import java.util.Objects;

public class MessageIdentification {
    private final Long id;
    private final Integer revision;

    public MessageIdentification(Long id, Integer revision) {
        this.id = id;
        this.revision = revision;
    }

    public Long getId() {
        return id;
    }

    public Integer getRevision() {
        return revision;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        MessageIdentification that = (MessageIdentification)o;
        return Objects.equals(id, that.id) && Objects.equals(revision, that.revision);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, revision);
    }

    @Override
    public String toString() {
        return "MessageIdentification{" + "id=" + id + ", revision=" + revision + '}';
    }
}
