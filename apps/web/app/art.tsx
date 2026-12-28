import Link from "next/link";
import paths from "../../../assets/icons/paths.json";
export type Glyph = keyof typeof paths;
export function Icon({ name }: { name: Glyph }) {
  return (
    <svg
      className="glyph"
      aria-hidden="true"
      viewBox="0 0 24 24"
      width="22"
      height="22"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.75"
      strokeLinejoin="round"
      strokeLinecap="round"
    >
      <path d={paths[name]} />
    </svg>
  );
}
export function Brand() {
  return (
    <Link className="brand" href="/" aria-label="Kitsue home">
      <svg aria-hidden="true" width="38" height="38" viewBox="0 0 40 40">
        <path fill="#29243D" d="M3 11 20 2 37 11 20 21Z" />
        <path fill="#6454B6" d="M3 15 18 24V38L3 29Z" />
        <path fill="#218370" d="M22 24 37 15V23L22 32ZM22 35 37 26V30L22 39Z" />
      </svg>
      Kitsue
    </Link>
  );
}
