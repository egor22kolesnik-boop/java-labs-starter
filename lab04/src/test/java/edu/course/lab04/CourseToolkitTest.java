package edu.course.lab04;

import java.util.HashMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookTest {
    private static final String ISBN = "42345235";

    @Test
    void findsValueByAnotherBookWithSameIsbn() {
        Book stored = new Book(ISBN, "Original title");
        // Новый объект String проверяет, что ISBN сравнивают по тексту, а не по ссылке.
        Book lookup = new Book(new String(ISBN), "Updated title");
        HashMap<Book, String> shelves = new HashMap<>();
        shelves.put(stored, "Shelf 3");

        assertNotSame(stored, lookup);
        assertEquals("Shelf 3", shelves.get(lookup));
    }

    @Test
    void booksWithSameIsbnAreEqualAndHaveSameHashCode() {
        Book first = new Book(ISBN, "Original title");
        Book second = new Book(new String(ISBN), "Updated title");

        assertTrue(first.equals(second));
        assertTrue(second.equals(first));
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void differentIsbnsAreNotEqualEvenWithTheSameTitle() {
        Book first = new Book(ISBN, "Same title");
        Book second = new Book("653645265", "Same title");

        assertFalse(first.equals(second));
    }

    @Test
    void bookIsNotEqualToNull() {
        Book book = new Book(ISBN, "Title");

        assertFalse(book.equals(null));
    }

    @Test
    void bookIsNotEqualToItsIsbnString() {
        Book book = new Book(ISBN, "Title");

        assertFalse(book.equals(ISBN));
    }
}

class SampleIdTest {
    @Test
    void sameDatasetNameAndObservationNumberGiveEqualKeysAndHashes() {
        SampleId first = new SampleId("train", 731);
        SampleId second = new SampleId(new String("train"), 731);

        assertNotSame(first, second);
        assertTrue(first.equals(second));
        assertTrue(second.equals(first));
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void differentDatasetNamesGiveDifferentKeys() {
        SampleId first = new SampleId("train", 731);
        SampleId second = new SampleId("validation", 731);

        assertFalse(first.equals(second));
    }

    @Test
    void differentObservationNumbersGiveDifferentKeys() {
        SampleId first = new SampleId("train", 731);
        SampleId second = new SampleId("train", 732);

        assertFalse(first.equals(second));
    }

    @Test
    void sampleIdIsNotEqualToNull() {
        SampleId id = new SampleId("train", 731);

        assertFalse(id.equals(null));
    }

    @Test
    void sampleIdIsNotEqualToAString() {
        SampleId id = new SampleId("train", 731);

        assertFalse(id.equals("train"));
    }
}

class DataSampleTest {
    @Test
    void returnsLabelPassedToConstructor() {
        DataSample sample = new DataSample("cat");

        assertEquals("cat", sample.getLabel());
    }
}

class SampleRegistryTest {
    @Test
    void emptyRegistryHasNoEntries() {
        SampleRegistry registry = new SampleRegistry();
        SampleId missing = new SampleId("train", 1);

        assertEquals(0, registry.size());
        assertFalse(registry.containsKey(missing));
        assertNull(registry.get(missing));
    }

    @Test
    void findsStoredSampleByAnotherEqualKey() {
        SampleRegistry registry = new SampleRegistry();
        SampleId stored = new SampleId("train", 731);
        SampleId lookup = new SampleId(new String("train"), 731);
        DataSample sample = new DataSample("cat");

        registry.put(stored, sample);

        assertNotSame(stored, lookup);
        assertTrue(registry.containsKey(lookup));
        assertSame(sample, registry.get(lookup));
        assertEquals(1, registry.size());
    }

    @Test
    void equalKeyReplacesValueWithoutIncreasingSize() {
        SampleRegistry registry = new SampleRegistry();
        SampleId first = new SampleId("train", 731);
        SampleId second = new SampleId(new String("train"), 731);
        DataSample original = new DataSample("cat");
        DataSample updated = new DataSample("dog");
        registry.put(first, original);
        assertEquals(1, registry.size());
        assertSame(original, registry.get(first));

        registry.put(second, updated);

        assertEquals(1, registry.size());
        assertSame(updated, registry.get(first));
        assertSame(updated, registry.get(second));
    }

    @Test
    void differentDatasetsAndObservationNumbersKeepSeparateValues() {
        SampleRegistry registry = new SampleRegistry();
        DataSample firstTrainingSample = new DataSample("cat");
        DataSample secondTrainingSample = new DataSample("dog");
        DataSample validationSample = new DataSample("bird");

        registry.put(new SampleId("train", 1), firstTrainingSample);
        registry.put(new SampleId("train", 2), secondTrainingSample);
        registry.put(new SampleId("validation", 1), validationSample);

        assertEquals(3, registry.size());
        assertSame(firstTrainingSample, registry.get(new SampleId("train", 1)));
        assertSame(secondTrainingSample, registry.get(new SampleId("train", 2)));
        assertSame(validationSample, registry.get(new SampleId("validation", 1)));
    }

    @Test
    void keepsDistinctSamplesWhenTheirIdsHaveTheSameHash() {
        SampleRegistry registry = new SampleRegistry();
        // «Aa» и «BB» имеют одинаковый String.hashCode(); номер у обоих одинаков.
        SampleId first = new SampleId("Aa", 7);
        SampleId second = new SampleId("BB", 7);
        DataSample cat = new DataSample("cat");
        DataSample dog = new DataSample("dog");
        assertFalse(first.equals(second));
        assertEquals(first.hashCode(), second.hashCode());

        registry.put(first, cat);
        registry.put(second, dog);

        assertEquals(2, registry.size());
        assertSame(cat, registry.get(new SampleId("Aa", 7)));
        assertSame(dog, registry.get(new SampleId("BB", 7)));
    }

    @Test
    void removesMappingByAnotherEqualKeyWithoutRemovingOtherEntries() {
        SampleRegistry registry = new SampleRegistry();
        SampleId stored = new SampleId("train", 731);
        SampleId other = new SampleId("train", 732);
        DataSample otherSample = new DataSample("dog");
        registry.put(stored, new DataSample("cat"));
        registry.put(other, otherSample);
        assertEquals(2, registry.size());

        registry.remove(new SampleId(new String("train"), 731));

        assertFalse(registry.containsKey(stored));
        assertNull(registry.get(stored));
        assertEquals(1, registry.size());
        assertSame(otherSample, registry.get(other));
    }

    @Test
    void removingAbsentKeyLeavesTheRegistryUnchanged() {
        SampleRegistry registry = new SampleRegistry();
        SampleId stored = new SampleId("train", 1);
        DataSample sample = new DataSample("cat");
        registry.put(stored, sample);

        registry.remove(new SampleId("validation", 1));

        assertEquals(1, registry.size());
        assertSame(sample, registry.get(stored));
    }

    @Test
    void twoRegistryInstancesDoNotShareEntries() {
        SampleRegistry first = new SampleRegistry();
        SampleRegistry second = new SampleRegistry();
        SampleId id = new SampleId("train", 1);
        DataSample sample = new DataSample("cat");

        first.put(id, sample);

        assertSame(sample, first.get(id));
        assertFalse(second.containsKey(id));
        assertEquals(0, second.size());
    }
}

class HashMapExperimentsTest {
    @Test
    void unequalKeysWithSameHashKeepDifferentValues() {
        String first = "Aa";
        String second = "BB";
        assertFalse(first.equals(second));
        assertEquals(first.hashCode(), second.hashCode());

        HashMap<String, String> samplesByKey = new HashMap<>();
        samplesByKey.put(first, "cat");
        samplesByKey.put(second, "dog");

        assertEquals(2, samplesByKey.size());
        assertEquals("cat", samplesByKey.get(new String(first)));
        assertEquals("dog", samplesByKey.get(new String(second)));
    }

    @Test
    void changingAStoredKeysHashCanBreakLookupWithoutRemovingTheEntry() {
        MutableKey key = new MutableKey(1);
        HashMap<MutableKey, String> samplesByKey = new HashMap<>();
        samplesByKey.put(key, "cat");
        assertEquals("cat", samplesByKey.get(key));
        int hashBeforeChange = key.hashCode();

        key.changeNumber(2);

        assertNotEquals(hashBeforeChange, key.hashCode());
        assertNull(samplesByKey.get(key));
        assertEquals(1, samplesByKey.size());
    }

    private static final class MutableKey {
        private int number;

        private MutableKey(int number) {
            this.number = number;
        }

        private void changeNumber(int number) {
            this.number = number;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof MutableKey key)) {
                return false;
            }
            return number == key.number;
        }

        @Override
        public int hashCode() {
            return number;
        }
    }
}
