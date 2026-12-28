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
      strokeWidth="1.8"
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
      <svg aria-hidden="true" viewBox="0 0 176 44" width="132" height="33">
        <g className="joint">
          <path
            fill="#E64B45"
            d="M3 20C3 10 10 3 20 3H38C39 3 40 4 40 5V7C40 11 37 14 33 14H20C16 14 14 17 14 20V26L3 30Z"
          />
          <path
            fill="#E64B45"
            d="M41 24C41 34 34 41 24 41H6C5 41 4 40 4 39V37C4 33 7 30 11 30H24C28 30 30 27 30 24V18L41 14Z"
          />
          <path
            fill="currentColor"
            d="M27 22A5 5 0 1 1 17 22A5 5 0 1 1 27 22"
          />
        </g>
        <path
          fill="currentColor"
          transform="translate(52 4)"
          fillRule="evenodd"
          d="M0 4H6V16L16 4H23L12 17L24 32H16L6 19V32H0Z M26 11H32V32H26Z M32.5 5A3.5 3.5 0 1 1 25.5 5A3.5 3.5 0 1 1 32.5 5 M38 5H44V11H50V16H44V24Q44 28 50 27V32Q38 34 38 25V16H35V11H38Z M71 17H65C65 14 59 14 59 17C59 20 72 17 72 26C72 35 53 35 52.5 25H58C59 29 66 29 66 26C66 23 53 26 53 17C53 8 70 8 71 17Z M75 11H81V23C81 29 90 29 90 23V11H96V32H90V30C86 35 75 33 75 23Z M121 23H106C106 28 113 30 115 26H121C118 36 99 35 99 21.5C99 7 122 6 121 23Z M106 19H115C114 14 107 14 106 19Z"
        />
      </svg>
    </Link>
  );
}
export function Optics() {
  return (
    <svg
      aria-hidden="true"
      width="0"
      height="0"
      style={{ position: "absolute" }}
    >
      <defs>
        <filter
          id="rim"
          x="0%"
          y="0%"
          width="100%"
          height="100%"
          colorInterpolationFilters="sRGB"
        >
          <feImage
            href="/rim.png"
            x="0%"
            y="0%"
            width="100%"
            height="100%"
            preserveAspectRatio="none"
            result="map"
          />
          <feDisplacementMap
            in="SourceGraphic"
            in2="map"
            scale="29"
            xChannelSelector="R"
            yChannelSelector="G"
          />
        </filter>
        <filter
          id="drop"
          x="0%"
          y="0%"
          width="100%"
          height="100%"
          colorInterpolationFilters="sRGB"
        >
          <feImage
            href="/drop.png"
            x="0%"
            y="0%"
            width="100%"
            height="100%"
            preserveAspectRatio="none"
            result="map"
          />
          <feDisplacementMap
            in="SourceGraphic"
            in2="map"
            scale="29"
            xChannelSelector="R"
            yChannelSelector="G"
          />
        </filter>
      </defs>
    </svg>
  );
}
