# 2. One Expo app replaces the web frontend

Date: 2026-12-30

## Status

Accepted

## Context

The first UI is a React and Vite web app in `frontend/`, built by Maven and served from the jar. The roadmap includes streak reminders and a Pomodoro timer that keeps running and alerts with the screen locked. Web apps have only limited notifications and background timers, especially on iOS, so these features need native apps. The web version still matters, so native apps cannot simply take its place.

Flutter was considered. It draws its web version on a canvas, which gives a worse web experience, and it would mean leaving TypeScript and rewriting the API layer and flow logic. Keeping the Vite app beside a separate native app was also possible, but every screen and flow would then be built and fixed twice.

## Decision

Mylo has one frontend: an Expo (React Native) app in TypeScript that runs on Android, iOS and the web.

It is introduced in two steps. First it is built in `mobile/` with every current screen and flow, while `frontend/` and the jar stay as they are. Then it replaces `frontend/`, and the jar serves its web export instead of the Vite build.

## Consequences

- Screens and flows are written once for all three platforms. Where a platform needs its own control, such as the date picker, the app has a separate file for it.
- Until the switch there are two frontends, and a change to the UI may have to be made in both. The jar keeps serving the old one.
- The Expo SDK decides the versions of React, React Native and the related libraries. They are upgraded together with the SDK, not one by one, even when newer versions exist.
- iOS apps can be built in Expo's cloud without a Mac, but cloud and store builds need an Expo account, which only the project owner can supply. Type checks and the web export do not need one.
- In production the jar serves both the web app and the API from one origin, so the web app needs no CORS there. CORS is off by default and exists for development and for hosting the web app separately; allowed origins are listed exactly.
- Native apps have no origin to fall back on, so their production builds must be given the API address.
