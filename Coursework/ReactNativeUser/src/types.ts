export type EventRecord = {
  id: string; name: string; event_date: string; location: string; organiser: string;
  event_type: string; event_status: string; description: string | null;
  contact_email: string | null; contact_phone: string | null;
};
export type SessionRecord = { id: string; event_id: string; name: string; session_time: string; speaker: string | null; room: string | null; session_type: string; description: string | null };
