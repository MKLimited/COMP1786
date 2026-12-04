import React, { useCallback, useEffect, useMemo, useState } from 'react';
import {
  ActivityIndicator,
  FlatList,
  Pressable,
  RefreshControl,
  StatusBar,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import { SafeAreaProvider, SafeAreaView } from 'react-native-safe-area-context';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { isSupabaseConfigured, supabase } from './src/lib/supabase';
import type { EventRecord } from './src/types';

const FAVOURITES_KEY = 'comp1786:favourite-event-ids';
const DATE_PATTERN = /^\d{4}-\d{2}-\d{2}$/;

export default function App() {
  return (
    <SafeAreaProvider>
      <EventManagerUserApp />
    </SafeAreaProvider>
  );
}

function EventManagerUserApp() {
  const [events, setEvents] = useState<EventRecord[]>([]);
  const [query, setQuery] = useState('');
  const [date, setDate] = useState('');
  const [favourites, setFavourites] = useState<string[]>([]);
  const [showOnlyFavourites, setShowOnlyFavourites] = useState(false);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState('');
  const [selected, setSelected] = useState<EventRecord | null>(null);

  const loadEvents = useCallback(async () => {
    if (!supabase || !isSupabaseConfigured) {
      setError('Configure the Supabase URL and publishable key in the .env file.');
      setLoading(false);
      setRefreshing(false);
      return;
    }

    setError('');
    try {
      let request = supabase
        .from('events')
        .select(
          'id,name,event_date,location,organiser,event_type,event_status,description,contact_email,contact_phone',
        )
        // The coursework asks the user app to list available events.
        // Do not filter by status here: Completed and Cancelled records should
        // also remain discoverable unless a dedicated status filter is added.
        .order('event_date', { ascending: true });

      const trimmedQuery = query.trim();
      if (trimmedQuery) {
        // Remove PostgREST OR-expression delimiters from user input.
        const safeQuery = trimmedQuery.replace(/[(),]/g, ' ').trim();
        if (safeQuery) {
          request = request.or(
            `name.ilike.%${safeQuery}%,description.ilike.%${safeQuery}%`,
          );
        }
      }

      if (date.trim()) {
        if (!DATE_PATTERN.test(date.trim())) {
          setError('Enter the date in YYYY-MM-DD format.');
          setEvents([]);
          return;
        }
        request = request.eq('event_date', date.trim());
      }

      const { data, error: queryError } = await request;
      if (queryError) {
        setError(queryError.message);
        setEvents([]);
      } else {
        setEvents((data ?? []) as EventRecord[]);
      }
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Unable to load events.');
      setEvents([]);
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, [query, date]);

  useEffect(() => {
    let active = true;
    AsyncStorage.getItem(FAVOURITES_KEY)
      .then((stored) => {
        if (!active || !stored) return;
        try {
          const parsed: unknown = JSON.parse(stored);
          if (Array.isArray(parsed) && parsed.every((item) => typeof item === 'string')) {
            setFavourites(parsed);
          }
        } catch {
          setFavourites([]);
        }
      })
      .catch(() => setError('Favourite preferences could not be loaded.'));
    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    void loadEvents();
  }, [loadEvents]);

  const toggleFavourite = async (eventId: string) => {
    const next = favourites.includes(eventId)
      ? favourites.filter((id) => id !== eventId)
      : [...favourites, eventId];
    setFavourites(next);
    try {
      await AsyncStorage.setItem(FAVOURITES_KEY, JSON.stringify(next));
    } catch {
      setError('The favourite could not be saved on this device.');
    }
  };

  const visibleEvents = useMemo(
    () => events.filter((event) => !showOnlyFavourites || favourites.includes(event.id)),
    [events, showOnlyFavourites, favourites],
  );

  const renderEvent = ({ item }: { item: EventRecord }) => (
    <Pressable
      style={styles.card}
      onPress={() => setSelected(item)}
      accessibilityRole="button"
      accessibilityLabel={`View details for ${item.name}`}
    >
      <View style={styles.cardTop}>
        <Text style={styles.date}>{item.event_date}</Text>
        <Pressable
          onPress={() => void toggleFavourite(item.id)}
          hitSlop={12}
          accessibilityRole="button"
          accessibilityLabel={favourites.includes(item.id) ? 'Remove favourite' : 'Add favourite'}
          accessibilityState={{ selected: favourites.includes(item.id) }}
        >
          <Text style={styles.star}>{favourites.includes(item.id) ? '★' : '☆'}</Text>
        </Pressable>
      </View>
      <Text style={styles.eventName}>{item.name}</Text>
      <Text style={styles.meta}>{item.event_type}  ·  {item.event_status}</Text>
      <Text style={styles.meta}>Location: {item.location}</Text>
      <Text style={styles.meta}>Organiser: {item.organiser}</Text>
      {item.description ? (
        <Text style={styles.description} numberOfLines={2}>{item.description}</Text>
      ) : null}
    </Pressable>
  );

  if (selected) {
    return (
      <SafeAreaView edges={['top', 'bottom']} style={styles.container}>
        <StatusBar barStyle="dark-content" />
        <Pressable
          style={styles.backButton}
          onPress={() => setSelected(null)}
          accessibilityRole="button"
          accessibilityLabel="Back to events"
          hitSlop={8}
        >
          <Text style={styles.back}>‹  BACK TO EVENTS</Text>
        </Pressable>
        <Text style={styles.detailTitle}>{selected.name}</Text>
        <Text style={styles.meta}>
          {selected.event_date} · {selected.event_type} · {selected.event_status}
        </Text>
        <Text style={styles.meta}>Location: {selected.location}</Text>
        <Text style={styles.meta}>Organiser: {selected.organiser}</Text>
        {selected.description ? <Text style={styles.description}>{selected.description}</Text> : null}
        {selected.contact_email ? <Text style={styles.meta}>Email: {selected.contact_email}</Text> : null}
        {selected.contact_phone ? <Text style={styles.meta}>Phone: {selected.contact_phone}</Text> : null}
        <Pressable
          style={styles.secondary}
          onPress={() => void toggleFavourite(selected.id)}
          accessibilityRole="button"
        >
          <Text style={styles.secondaryText}>
            {favourites.includes(selected.id) ? 'Remove from favourites' : 'Add to favourites'}
          </Text>
        </Pressable>
      </SafeAreaView>
    );
  }

  return (
    <SafeAreaView edges={['top', 'bottom']} style={styles.container}>
      <StatusBar barStyle="dark-content" />
      <View style={styles.header}>
        <Text style={styles.eyebrow}>EVENT MANAGER</Text>
        <Text style={styles.title}>Discover events</Text>
        <Text style={styles.subtitle}>Find the next event worth attending.</Text>
      </View>
      <TextInput
        value={query}
        onChangeText={setQuery}
        placeholder="Search event name or description"
        placeholderTextColor="#7D8792"
        style={styles.input}
        accessibilityLabel="Search events by name or description"
      />
      <TextInput
        value={date}
        onChangeText={setDate}
        placeholder="Filter date (YYYY-MM-DD)"
        placeholderTextColor="#7D8792"
        style={styles.input}
        accessibilityLabel="Filter events by date"
      />
      <Pressable
        style={[styles.filter, showOnlyFavourites && styles.filterActive]}
        onPress={() => setShowOnlyFavourites((value) => !value)}
        accessibilityRole="button"
        accessibilityState={{ selected: showOnlyFavourites }}
      >
        <Text style={[styles.filterText, showOnlyFavourites && styles.filterTextActive]}>
          {showOnlyFavourites ? '★  Showing favourites' : '☆  Show favourites only'}
        </Text>
      </Pressable>
      {error ? <Text style={styles.error} accessibilityRole="alert">{error}</Text> : null}
      {loading ? (
        <ActivityIndicator style={{ marginTop: 30 }} size="large" color="#173A5E" />
      ) : (
        <FlatList
          data={visibleEvents}
          keyExtractor={(item) => item.id}
          renderItem={renderEvent}
          contentContainerStyle={styles.listContent}
          refreshControl={
            <RefreshControl
              refreshing={refreshing}
              onRefresh={() => {
                setRefreshing(true);
                void loadEvents();
              }}
            />
          }
          ListEmptyComponent={
            <Text style={styles.empty}>No events match your search or date filter.</Text>
          }
        />
      )}
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#F3F5F7', paddingHorizontal: 18 },
  header: { paddingTop: 16, paddingBottom: 12 },
  eyebrow: { color: '#47718F', fontSize: 11, fontWeight: '800', letterSpacing: 1.5 },
  title: { color: '#122D49', fontSize: 29, fontWeight: '800', marginTop: 5 },
  subtitle: { color: '#637181', fontSize: 14, marginTop: 4 },
  input: { height: 48, backgroundColor: '#FFFFFF', borderRadius: 12, borderWidth: 1, borderColor: '#DCE3EA', paddingHorizontal: 13, marginBottom: 9, color: '#162D43' },
  filter: { borderRadius: 10, borderWidth: 1, borderColor: '#DCE3EA', padding: 11, alignSelf: 'flex-start', marginBottom: 12 },
  filterActive: { backgroundColor: '#173A5E', borderColor: '#173A5E' },
  filterText: { color: '#173A5E', fontWeight: '700' },
  filterTextActive: { color: '#FFFFFF' },
  card: { backgroundColor: '#FFFFFF', borderRadius: 16, padding: 15, marginBottom: 11, borderWidth: 1, borderColor: '#E1E7EC' },
  cardTop: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  date: { color: '#4D718F', fontSize: 12, fontWeight: '700' },
  star: { fontSize: 25, color: '#D28A2D' },
  eventName: { fontSize: 18, fontWeight: '800', color: '#122D49', marginTop: 5 },
  meta: { fontSize: 12, color: '#687788', marginTop: 5 },
  description: { fontSize: 13, color: '#3F4E5E', lineHeight: 19, marginTop: 8 },
  empty: { textAlign: 'center', color: '#718092', marginTop: 40 },
  error: { color: '#B63D36', marginVertical: 10 },
  backButton: { alignSelf: 'flex-start', minHeight: 48, justifyContent: 'center', paddingHorizontal: 8, paddingVertical: 10, marginTop: 4, marginBottom: 16 },
  back: { color: '#315F80', fontWeight: '800', fontSize: 13, letterSpacing: 0.5 },
  detailTitle: { fontSize: 26, fontWeight: '800', color: '#122D49', marginBottom: 8 },
  secondary: { marginTop: 20, backgroundColor: '#173A5E', padding: 14, borderRadius: 12, alignItems: 'center' },
  secondaryText: { color: '#FFFFFF', fontWeight: '800' },
  listContent: { paddingBottom: 28 },
});
