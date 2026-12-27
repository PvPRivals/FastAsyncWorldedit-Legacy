package com.boydti.fawe.object.io;

import java.io.ByteArrayOutputStream;
import java.util.concurrent.Callable;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;

public class PGZIPBlock implements Callable<byte[]> {
    public PGZIPBlock(final PGZIPOutputStream parent) {
        this.parent = parent;
    }

    private final PGZIPOutputStream parent;
    public static final int SIZE = 64 * 1024;
    // private final int index;
    protected final byte[] in = new byte[SIZE];
    protected int in_length = 0;

    /*
     public Block(@Nonnegative int index) {
     this.index = index;
     }
     */
    // Only on worker thread
    @Override
    public byte[] call() throws Exception {
        // LOG.info("Processing " + this + " on " + Thread.currentThread());

        ByteArrayOutputStream buf = new ByteArrayOutputStream(in.length);   // Overestimate output size required.
        Deflater def = parent.newDeflater();
        try {
            DeflaterOutputStream str = PGZIPOutputStream.newDeflaterOutputStream(buf, def);
            str.write(in, 0, in_length);
            str.flush();
        } finally {
            // Its native memory would otherwise stay allocated until the garbage collector finds it.
            def.end();
        }

        // return Arrays.copyOf(in, in_length);
        return buf.toByteArray();
    }

    @Override
    public String toString() {
        return "Block" /* + index */ + "(" + in_length + "/" + in.length + " bytes)";
    }
}