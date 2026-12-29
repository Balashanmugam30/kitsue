"""Strict data at the trust boundary. Monetary quantities are INR paise."""

from datetime import datetime
from typing import Annotated, Literal
from uuid import UUID

from pydantic import (
    BaseModel,
    ConfigDict,
    Field,
    HttpUrl,
    StringConstraints,
    model_validator,
)

Text = Annotated[str, StringConstraints(strip_whitespace=True, max_length=2000)]
Name = Annotated[
    str, StringConstraints(strip_whitespace=True, min_length=1, max_length=120)
]
Amount = Annotated[int, Field(strict=True, ge=0, le=100000000)]
Count = Annotated[int, Field(strict=True, ge=1, le=999)]


class Record(BaseModel):
    model_config = ConfigDict(extra="forbid", str_strip_whitespace=True, strict=True)


class Component(Record):
    name: Name
    price: Amount | None
    kind: Name
    source: Name | None
    caps: list[Name]
    spec: Name


class Plan(Record):
    id: Name
    title: Name
    domain: Name
    level: int = Field(ge=0, le=5)
    hours: Count
    team: Count
    kind: Name
    image: Name
    goal: Name
    skill: Name
    source: Name
    steps: list[Text] = Field(min_length=1)
    code: Text
    risk: Text
    bom: dict[Name, Count]
    optional: dict[Name, Count]
    path: Name
    target: Name
    caps: list[Name]
    stage: Name
    mode: Literal["Hardware", "Software"]


class Catalog(Record):
    version: int
    currency: Literal["INR"]
    levels: list[Name]
    sources: dict[Name, HttpUrl]
    parts: dict[Name, Component]
    plans: list[Plan]

    @model_validator(mode="after")
    def references(self):
        ids = set()
        for p in self.plans:
            if (
                p.id in ids
                or p.source not in self.sources
                or p.bom.keys() & p.optional.keys()
            ):
                raise ValueError("Invalid plan reference")
            ids.add(p.id)
            if (p.bom.keys() | p.optional.keys()) - self.parts.keys():
                raise ValueError("Missing component")
            if p.caps and not set(p.caps) <= set(self.parts[p.id].caps):
                raise ValueError("Unsupported controller")
        return self


class Inventory(Record):
    model: Name
    count: Count
    confirmed: bool
    condition: Literal["working", "unknown", "broken"] = "working"
    notes: Text = ""
    source: Literal["manual"] = "manual"


class Preferences(Record):
    budget: Amount = 100000
    interests: list[Name] = []
    skills: list[Name] = []
    objective: Text = ""
    level: int = Field(default=1, ge=0, le=5)
    experience: int = Field(default=1, ge=0, le=5)
    hours: Count = 8
    team: Count = 1
    stage: Text = ""
    mode: Literal["Hardware", "Software", "Any"] = "Any"


class Request(Record):
    preferences: Preferences = Preferences()
    inventory: list[Inventory] = Field(default_factory=list, max_length=100)
    query: Text = ""
    within_budget: bool = False

    @model_validator(mode="after")
    def unique_stock(self):
        if len({row.model for row in self.inventory}) != len(self.inventory):
            raise ValueError("Combine quantities into one row for each exact model")
        return self


class Idea(Record):
    original: Annotated[str, StringConstraints(min_length=1, max_length=2000)]
    goal: Text = ""
    constraints: Text = ""
    equipment: Text = ""
    output: Text = ""
    capabilities: list[Name] = []
    preferences: Preferences = Preferences()
    template: Name | None = None


class Swap(Record):
    to: Name
    revision: Count
    confirm: bool
    remove_wifi: bool = False


class Note(Record):
    body: Annotated[
        str, StringConstraints(strip_whitespace=True, min_length=1, max_length=2000)
    ]
    kind: Literal["observation", "test"] = "observation"
    revision: Count


class Revision(Record):
    revision: Count
    goal: Name
    constraints: Text
    confirmed: bool


class PriceObservation(Record):
    part: Name
    supplier: HttpUrl
    currency: Literal["INR"]
    amount: Amount
    observed_at: datetime


class Procedure(Record):
    id: UUID
    plan: Name
    revision: Count
    model_version: Name
    asset: HttpUrl
    tracking: Literal["marker", "world"]
    checks: list[Name]
