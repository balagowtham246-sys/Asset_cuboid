import { Activity } from "lucide-react";

export default function FeedItem({ item }) {
  return (
    <div className="feed-item">
      <Activity size={16} />
      <div>
        <strong>{item.message}</strong>
        <span>{item.at}</span>
      </div>
    </div>
  );
}
