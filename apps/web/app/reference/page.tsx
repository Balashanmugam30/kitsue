import { Brand, Icon, Glyph } from "../art";
import icons from "../../../../assets/icons/paths.json";
export default function Reference() {
  return (
    <main className="wrap reference">
      <Brand />
      <h1>Motion & icons</h1>
      <p>
        Reload to see the three brand pieces assemble. Focus a symbol to test
        its active state. Reduced motion removes the travel.
      </p>
      <div>
        {(Object.keys(icons) as Glyph[]).map((k) => (
          <a key={k} href={"#" + k} id={k}>
            <Icon name={k} />
            {k}
          </a>
        ))}
      </div>
    </main>
  );
}
