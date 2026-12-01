
package io.github.hyfsy.frame.examples.imd;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.*;

import com.alibaba.fastjson.JSON;
import com.hyf.hotrefresh.common.util.FileUtils;
import com.hyf.hotrefresh.common.util.IOUtils;

public class ImdUtil {

    private static final String VERSION = "1.2.2";

    public static void main(String[] args) throws Exception {
        InputStream inputStream = ImdUtil.class.getClassLoader().getResourceAsStream("hungarian_4k_hd.json");
        byte[] content = IOUtils.readAsByteArray(inputStream);
        String json = toJson(content, 4, VERSION);
        byte[] imd = toImd(json);
        System.out.println(Arrays.equals(content, imd));
    }

    public static void imdToJson(String imdFilePath, String jsonFilePath, int key) {
        try {
            FileInputStream fis = new FileInputStream(imdFilePath);
            byte[] buffer = IOUtils.readAsByteArray(fis);
            String json = toJson(buffer, key, VERSION);
            FileUtils.safeWrite(new File(jsonFilePath),
                new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void jsonToImd(String jsonFilePath, String imdFilePath) {
        try {
            FileInputStream fis = new FileInputStream(jsonFilePath);
            byte[] buffer = toImd(IOUtils.readAsString(fis));
            FileUtils.safeWrite(new File(imdFilePath), new ByteArrayInputStream(buffer));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static String toJson(byte[] buf, int key, String version) {

        Result result = new Result();
        result.version = version;
        for (int i = 0; i < key; i++) {
            Track track = new Track();
            track.track = 3 + i;
            result.tracks.add(track);
        }

        ByteBuffer buffer = ByteBuffer.wrap(buf);
        // buffer.order(ByteOrder.LITTLE_ENDIAN); // 小端序
        int durationtime = buffer.getInt();
        result.durationtime = durationtime;

        // 时间戳数
        int sectionNum = buffer.getInt();
        double bpm = buffer.getDouble();
        result.tempo = bpm;

        double beatTime = 60000 / bpm;
        double tickTime = beatTime / 48;

        result.duration = Math.round(durationtime / tickTime);

        int offset = 14 + sectionNum * 12;
        int noteRows = buffer.getInt(offset - 4);

        for (int i = 0; i < noteRows; i++) {
            Note note = new Note();
            int type = buffer.getChar(offset);
            offset += 2;

            int time = buffer.getInt(offset);
            // note.time = time
            note.tick = Math.round(time / tickTime);
            offset += 4;

            int pos = buffer.get(offset);
            result.tracks.get(pos).note.add(note);
            offset++;

            // 注意滑箭有负数，因此动作值不能用 UInt 读取
            int actionValue = buffer.getInt(offset);
            offset += 4;

            System.out.println(time + "  " + actionValue);

            resolveNote(note, type, pos + 3, actionValue, tickTime);
        }
        return JSON.toJSONString(result);
    }

    private static byte[] toImd(String json) {
        Result result = JSON.parseObject(json, Result.class);

        // TODO ?
        double bpm = result.tempo;

        // 每拍长度
        double beatTime = 60000 / bpm;
        double tickTime = beatTime / 48;

        // 谱面列表
        List<Note> notesList = new ArrayList<>();
        for (Track track : result.tracks) {
            for (Note note : track.note) {
                note.track = track.track;
                note.time = Math.round(note.tick * tickTime);
                note.time_dur = Math.round(note.dur * tickTime);
            }
            notesList.addAll(track.note);
        }
        notesList.sort(new Comparator<Note>() {
            @Override
            public int compare(Note a, Note b) {
                // 粗排序
                if (a.tick != b.tick) {
                    return (int)(a.tick - b.tick);
                }
                if (a.isEnd != b.isEnd) {
                    return (int)(a.isEnd - b.isEnd);
                }
                // Number(false) - Number(true)
                // -1
                // Number(true) - Number(false)
                // 1
                // Number(true) - Number(true)
                // 0
                // Number(false) - Number(false)
                // 0
                boolean tap = isTap(b);
                boolean tap1 = isTap(a);
                int tapNum = tap ? 1 : 0;
                int tapNum1 = tap1 ? 1 : 0;
                int tapDelta = tapNum - tapNum1;
                if (tapDelta != 0) {
                    return tapDelta;
                }

                boolean slide = isSlide(b);
                boolean slide1 = isSlide(a);
                int slideNum = slide ? 1 : 0;
                int slideNum1 = slide1 ? 1 : 0;
                int slideDelta = slideNum - slideNum1;
                if (slideDelta != 0) {
                    return slideDelta;
                }

                // int tapDelta = Number(isTap(b)) - Number(isTap(a));
                // if (tapDelta != 0) {
                // return tapDelta;
                // }
                // int slideDelta = Number(isSlide(b)) - Number(isSlide(a));
                // if (slideDelta != 0) {
                // return slideDelta;
                // }
                return (int)(a.track - b.track);
            }
        });

        long duration = getDuration(notesList);
        double durationtime = duration * tickTime;

        // 时间戳数
        long sectionNum = (long)Math.ceil(durationtime / beatTime) + 1;

        // 提取面条
        sortNotes(notesList);

        // imd 字节数
        long imdByteNum = 14 + sectionNum * 12 + notesList.size() * 11L;

        // imd 二进制
        // TODO overflow?
        ByteBuffer imdBytes = ByteBuffer.allocate((int)imdByteNum);
        imdBytes.order(ByteOrder.LITTLE_ENDIAN); // 小端序

        writeInt(imdBytes, durationtime, 0, 4);
        writeInt(imdBytes, sectionNum, 4, 4);

        int offset = 8;
        for (int i = 0; i < sectionNum; i++) {
            writeInt(imdBytes, Math.floor(beatTime * i), offset, 4);
            offset += 4;
            writeFloat(imdBytes, (float) bpm, offset);
            offset += 8;
        }

        writeInt(imdBytes, 3, offset, 1);
        offset++;
        writeInt(imdBytes, 3, offset, 1);
        offset++;

        writeInt(imdBytes, notesList.size(), offset, 4);
        offset += 4;

        for (Note note : notesList) {
            long typeValue = noteTypeValue(note);
            writeInt(imdBytes, typeValue, offset, 2);
            offset += 2;
            writeInt(imdBytes, note.time, offset, 4);
            offset += 4;
            writeInt(imdBytes, note.track - 3, offset, 1);
            offset++;
            writeInt(imdBytes, noteDuration(note), offset, 4);
            offset += 4;
        }

        return imdBytes.array();
    }

    private static long noteTypeValue(Note note) {
        if (note.toTrack == 0) {
            return 0;
        }

        // attr 值说明： - 0 单点 - 3 动作 开始 - 4 动作 进行中 / 结束

        boolean isHold = note.toTrack == note.track;
        if (note.isEnd == 1 && note.attr == 3) {
            // 单滑键
            return !isHold ? 1 : 2;
        }
        if (note.isEnd == 1 && note.attr == 4) {
            // 折线末尾
            return !isHold ? 161 : 162;
        }
        if (note.isEnd == 0 && note.attr == 3) {
            // 折线开始
            return !isHold ? 97 : 98;
        }
        // 折线中间
        return !isHold ? 33 : 34;
    }

    private static long noteDuration(Note note) {
        if (note.toTrack == 0) {
            return 0;
        }
        if (note.toTrack == note.track) {
            return note.time_dur;
        }
        return note.toTrack - note.track;
    }

    private static void sortNotes(List<Note> notes) {
        Iterator<Note> iterator = notes.iterator();
        int i = 0;
        while (iterator.hasNext()) {
            Note note = iterator.next();
            if (isSingleAction(note)) {
                continue;
            }

            if (isLineStart(note)) {
                List<Note> tempNotes = new ArrayList<>();
                Integer j = i + 1;
                Note cur = note;
                do {
                    j = lineNextNode(notes, cur, j);
                    if (j != null) {
                        Note removed = notes.remove((int)j);
                        cur = removed;
                        tempNotes.add(removed);
                        // List<Note> spliceNodes = notes.splice(j, 1);
                        // cur = spliceNodes.get(0);
                        // tempNotes.add(spliceNodes.get(0));
                    }
                } while (j != null);
                notes.addAll(i + 1, tempNotes);
                // notes.splice(i + 1, 0, ...tempNotes);
                i += tempNotes.size();
                continue;
            }

            if (isLineProcess(note) || isLineEnd(note)) {
                throw new RuntimeException("Found invalid broken line!");
            }
            i++;
        }
    }

    private static void writeInt(ByteBuffer bytes, Number value, int from, int len) {
        if (len == 1) {
            bytes.put(from, value.byteValue());
        } else if (len == 2) {
            bytes.putShort(from, value.shortValue());
        } else if (len == 4) {
            bytes.putInt(from, value.intValue());
        } else {
            throw new RuntimeException("Invalid int length!");
        }
    }

    private static void writeFloat(ByteBuffer bytes, float value, int from) {
        bytes.putFloat(from, value);
    }

    private static Integer lineNextNode(List<Note> notes, Note note, int index) {
        if (note.isEnd == 1) {
            return null;
        }

        boolean isHoldNote = isHold(note);
        for (int i = index; i < notes.size(); i++) {
            Note cur = notes.get(i);
            if (isHoldNote && (isLineProcess(cur) || isLineEnd(cur)) && cur.track == note.track &&
            // 因为舍入问题，先这样写判断条件，以后再详细考虑
                Math.abs(cur.tick - note.tick - note.dur) <= 1) {
                return i;
            }
            if (isHoldNote && cur.tick - note.tick - note.dur > 1) {
                return null;
            }
            if (!isHoldNote && (isLineProcess(cur) || isLineEnd(cur)) && cur.track == note.toTrack
                && cur.tick == note.tick) {
                return i;
            }
            if (!isHoldNote && cur.tick > note.tick) {
                return null;
            }
        }
        return null;
    }

    private static long getDuration(List<Note> notes) {
        Note lastNode = notes.get(notes.size() - 1);
        long latestTick = lastNode.tick + lastNode.dur;
        for (int i = notes.size() - 2; i >= 0; i--) {
            Note note = notes.get(i);
            long endTick = note.tick + note.dur;
            if (endTick > latestTick) {
                latestTick = endTick;
            }
        }
        // 假定歌曲结束时间为最后一个动作完成后的 4 拍之后
        return latestTick + 4 * 48;
    }

    private static boolean isTap(Note note) {
        return note.toTrack == 0;
    }

    private static boolean isHold(Note note) {
        return note.toTrack == note.track;
    }

    private static boolean isSlide(Note note) {
        return !isHold(note) && !isTap(note);
    }

    private static boolean isSingleAction(Note note) {
        return isTap(note) || (note.isEnd == 1 && note.attr == 3);
    }

    private static boolean isLineStart(Note note) {
        return note.isEnd == 0 && note.attr == 3;
    }

    private static boolean isLineProcess(Note note) {
        return note.isEnd == 0 && note.attr == 4;
    }

    private static boolean isLineEnd(Note note) {
        return note.isEnd == 1 && note.attr == 4;
    }

    private static void resolveNote(Note note, int type, int track, int actionValue, double tickTime) {
        if (type == 0) {
            // 单点
            return;
        }

        boolean isHold = (type % 2) == 0;
        note.toTrack = isHold ? track : track + actionValue;
        // note.time_dur = actionValue
        note.dur = isHold ? Math.round(actionValue / tickTime) : 0;

        if (type < 32) {
            // 单按单滑
            note.attr = 3;
            note.isEnd = 1;
        } else if (type < 96) {
            // 折线中间
            note.attr = 4;
        } else if (type < 160) {
            // 折线开始
            note.attr = 3;
        } else {
            // 折线结束
            note.attr = 4;
            note.isEnd = 1;
        }
    }

    public static class Result {
        String signature = "BNDQ";
        String version = "1.2.2";
        double durationtime;
        double tempo;
        long duration;
        List<Track> tracks = new ArrayList<>();

        public String getSignature() {
            return signature;
        }

        public void setSignature(String signature) {
            this.signature = signature;
        }

        public String getVersion() {
            return version;
        }

        public void setVersion(String version) {
            this.version = version;
        }

        public double getDurationtime() {
            return durationtime;
        }

        public void setDurationtime(double durationtime) {
            this.durationtime = durationtime;
        }

        public double getTempo() {
            return tempo;
        }

        public void setTempo(double tempo) {
            this.tempo = tempo;
        }

        public long getDuration() {
            return duration;
        }

        public void setDuration(long duration) {
            this.duration = duration;
        }

        public List<Track> getTracks() {
            return tracks == null ? new ArrayList<>() : tracks;
        }

        public void setTracks(List<Track> tracks) {
            this.tracks = tracks;
        }
    }

    public static class Track {
        long track;
        List<Note> note = new ArrayList<>();

        public long getTrack() {
            return track;
        }

        public void setTrack(long track) {
            this.track = track;
        }

        public List<Note> getNote() {
            return note == null ? new ArrayList<>() : note;
        }

        public void setNote(List<Note> note) {
            this.note = note;
        }
    }

    public static class Note {
        long tick = 0;
        long key = 0;
        long dur = 0;
        long isEnd = 0;
        long toTrack = 0;
        long volume = 127;
        long pan = 64;
        long attr = 0;
        // TODO imd -> json 无用？
        long track;
        long time;
        long time_dur;

        public long getTick() {
            return tick;
        }

        public void setTick(long tick) {
            this.tick = tick;
        }

        public long getKey() {
            return key;
        }

        public void setKey(long key) {
            this.key = key;
        }

        public long getDur() {
            return dur;
        }

        public void setDur(long dur) {
            this.dur = dur;
        }

        public long getIsEnd() {
            return isEnd;
        }

        public void setIsEnd(long isEnd) {
            this.isEnd = isEnd;
        }

        public long getToTrack() {
            return toTrack;
        }

        public void setToTrack(long toTrack) {
            this.toTrack = toTrack;
        }

        public long getVolume() {
            return volume;
        }

        public void setVolume(long volume) {
            this.volume = volume;
        }

        public long getPan() {
            return pan;
        }

        public void setPan(long pan) {
            this.pan = pan;
        }

        public long getAttr() {
            return attr;
        }

        public void setAttr(long attr) {
            this.attr = attr;
        }

        public long getTrack() {
            return track;
        }

        public void setTrack(long track) {
            this.track = track;
        }

        public long getTime() {
            return time;
        }

        public void setTime(long time) {
            this.time = time;
        }

        public long getTime_dur() {
            return time_dur;
        }

        public void setTime_dur(long time_dur) {
            this.time_dur = time_dur;
        }
    }
}
